package com.antigravity.pitchy

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Process

internal object Tuner {
    init { System.loadLibrary("pitchy") }
    external fun strings(preset: Int): IntArray
    external fun frequency(note: Int, reference: Int): Float
    external fun process(
        samples: ShortArray, rate: Int, preset: Int, lock: Int, reference: Int, out: FloatArray
    ): Boolean
}

internal data class Tuning(val preset: Int = 0, val lock: Int = -1, val reference: Int = 440)
internal data class Reading(val target: Int, val cents: Float, val hz: Float)
internal data class Signal(val tuning: Tuning, val reading: Reading? = null, val failed: Boolean = false)

private const val BLOCK = 1536 // pitchy::BLOCK, samples, not bytes

// Called only after checking RECORD_AUDIO in the resumed activity.
@SuppressLint("MissingPermission")
private fun openRecorder(): AudioRecord {
    val channel = AudioFormat.CHANNEL_IN_MONO
    val encoding = AudioFormat.ENCODING_PCM_16BIT
    for (rate in listOf(48000, 44100)) {
        val minimum = AudioRecord.getMinBufferSize(rate, channel, encoding)
        if (minimum <= 0) continue
        val recorder = try {
            AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, rate, channel, encoding,
                maxOf(minimum, 4 * BLOCK))
        } catch (_: IllegalArgumentException) {
            continue
        }
        if (recorder.state == AudioRecord.STATE_INITIALIZED) return recorder
        recorder.release()
    }
    error("No supported microphone format")
}

/** One thread per session keeps blocking reads, JNI and DSP off the UI thread. */
internal class Microphone(
    private val settings: () -> Tuning,
    private val publish: (Signal) -> Unit
) : Thread("Pitchy input") {
    override fun run() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val pcm = ShortArray(BLOCK)
            val out = FloatArray(3)
            val recorder = openRecorder()
            try {
                recorder.startRecording()
                check(recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING)
                while (!isInterrupted) {
                    var offset = 0
                    while (offset < BLOCK && !isInterrupted) {
                        val count = recorder.read(pcm, offset, BLOCK - offset, AudioRecord.READ_BLOCKING)
                        check(count > 0)
                        offset += count
                    }
                    if (isInterrupted) break
                    val t = settings()
                    val found = Tuner.process(pcm, recorder.sampleRate, t.preset, t.lock, t.reference, out)
                    publish(Signal(t, if (found) Reading(out[0].toInt(), out[1], out[2]) else null))
                }
            } finally {
                recorder.release()
            }
        } catch (_: RuntimeException) {
            if (!isInterrupted) publish(Signal(settings(), failed = true))
        }
    }
}
