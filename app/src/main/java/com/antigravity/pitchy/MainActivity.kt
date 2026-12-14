package com.antigravity.pitchy

import android.Manifest.permission.RECORD_AUDIO
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.core.content.edit

internal enum class Input { READY, LISTENING, DENIED, FAILED, PAUSED }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PitchyTheme { InstrumentTuner() } }
    }

    @Composable
    private fun InstrumentTuner() {
        val preferences = remember { getSharedPreferences("tuner", MODE_PRIVATE) }
        var preset by rememberSaveable { mutableIntStateOf(preferences.getInt("preset", 0)) }
        var reference by rememberSaveable { mutableIntStateOf(preferences.getInt("a4", 440)) }
        var locked by rememberSaveable { mutableIntStateOf(-1) }
        val tuning = Tuning(preset, locked, reference)
        val current = rememberUpdatedState(tuning)
        val strings = remember(preset) { Tuner.strings(preset).toList() }
        val goal = remember(locked, reference) {
            if (locked >= 0) Tuner.frequency(locked, reference) else null
        }

        var granted by remember { mutableStateOf(checkSelfPermission(RECORD_AUDIO) == PERMISSION_GRANTED) }
        var denied by rememberSaveable { mutableStateOf(false) }
        var active by rememberSaveable { mutableStateOf(granted) }
        var resumed by remember { mutableStateOf(false) }
        var failed by remember { mutableStateOf(false) }
        val permission = rememberLauncherForActivityResult(RequestPermission()) {
            granted = it
            active = it
            denied = !it
        }
        LifecycleResumeEffect(Unit) {
            granted = checkSelfPermission(RECORD_AUDIO) == PERMISSION_GRANTED
            if (granted && denied) {
                active = true
                denied = false
            }
            resumed = true
            onPauseOrDispose { resumed = false }
        }
        val listening = resumed && active && granted && !failed
        val view = LocalView.current
        var signal by remember(listening) { mutableStateOf<Signal?>(null) }
        DisposableEffect(listening) {
            val worker = if (listening) {
                view.keepScreenOn = true
                Microphone({ current.value }) { signal = it }.apply { start() }
            } else null
            onDispose {
                worker?.interrupt()
                view.keepScreenOn = false
            }
        }
        if (signal?.failed == true) LaunchedEffect(signal) { failed = true }
        val status = when {
            !granted && denied -> Input.DENIED
            !granted -> Input.READY
            failed -> Input.FAILED
            listening -> Input.LISTENING
            else -> Input.PAUSED
        }
        TunerScreen(tuning, strings, signal?.takeIf { it.tuning == tuning }?.reading, status,
            goal = goal,
            onChange = {
                preset = it.preset
                locked = it.lock
                reference = it.reference
                preferences.edit {
                    putInt("preset", preset)
                    putInt("a4", reference)
                }
            },
            onMic = {
                when {
                    denied && !granted && !shouldShowRequestPermissionRationale(RECORD_AUDIO) ->
                        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", packageName, null)))
                    !granted -> permission.launch(RECORD_AUDIO)
                    else -> {
                        active = failed || !active
                        failed = false
                    }
                }
            }
        )
    }
}
