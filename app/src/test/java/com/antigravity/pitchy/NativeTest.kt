package com.antigravity.pitchy

import kotlin.math.*
import org.junit.Test

class NativeTest {
    @Test fun guitarThroughJni() {
        check(Tuner.frequency(45, 440) == 110f)
        check(Tuner.strings(0).isEmpty())
        check(Tuner.strings(1).contentEquals(intArrayOf(40, 45, 50, 55, 59, 64)))
        val out = FloatArray(3)
        var found = false
        repeat(8) { block ->
            val samples = ShortArray(1536) {
                val t = (block * 1536 + it) / 48000.0
                (sin(2 * PI * t * 110) * 12000).toInt().toShort()
            }
            found = Tuner.process(samples, 48000, 1, -1, 440, out)
        }
        check(found && out[0] == 45f && abs(out[1]) < 1f && abs(out[2] - 110f) < 0.1f)
        check(!Tuner.process(ShortArray(1536), 48000, 1, -1, 440, out))
    }
}
