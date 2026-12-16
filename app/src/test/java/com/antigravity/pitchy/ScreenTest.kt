package com.antigravity.pitchy

import android.graphics.Bitmap
import androidx.compose.runtime.*
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [37], qualifiers = "en-rUS-w412dp-h868dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(name: String) {
        val image = compose.runOnIdle {
            val root = compose.activity.findViewById<android.view.View>(android.R.id.content)
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also {
                root.draw(Canvas(it))
            }
        }
        val path = File("build/screenshots/$name.png")
        path.parentFile?.mkdirs()
        path.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun pitchClassOctaveAndAutomaticMode() {
        var tuning by mutableStateOf(Tuning())
        compose.setContent {
            PitchyTheme(dark = false, dynamic = false) {
                TunerScreen(tuning, emptyList(), null, Input.READY, { tuning = it }, {})
            }
        }
        compose.onNodeWithText("Start tuning").assertIsDisplayed()
        capture("chromatic")
        compose.onNodeWithText("F♯").performClick()
        compose.runOnIdle { check(tuning.lock == 66) }
        compose.onNodeWithContentDescription("Lower octave").performClick()
        compose.runOnIdle { check(tuning.lock == 54) }
        compose.onNodeWithText("Auto").performClick()
        compose.runOnIdle { check(tuning.lock == -1) }
    }

    @Test fun chooseDropD() {
        var tuning by mutableStateOf(Tuning(lock = 40))
        compose.setContent {
            PitchyTheme(dark = false, dynamic = false) {
                TunerScreen(tuning, Tuner.strings(tuning.preset).toList(), null,
                    Input.READY, { tuning = it }, {})
            }
        }
        compose.onNodeWithText("Chromatic").performClick()
        compose.onNodeWithText("Guitar").performClick()
        compose.onNodeWithText("Drop D").performClick()
        compose.runOnIdle { check(tuning == Tuning(preset = 7)) }
        compose.onNodeWithText("Guitar · Drop D").assertExists()
        compose.onNodeWithText("D2").performClick()
        compose.runOnIdle { check(tuning.lock == 38) }
    }

    @Test fun stringLockAndPause() {
        var tuning by mutableStateOf(Tuning(preset = 1))
        var paused by mutableStateOf(false)
        compose.setContent {
            PitchyTheme(dark = true, dynamic = false) {
                TunerScreen(tuning, listOf(40, 45, 50, 55, 59, 64),
                    if (paused) null else Reading(45, -8f, 109.5f),
                    if (paused) Input.PAUSED else Input.LISTENING, { tuning = it }, { paused = true })
            }
        }
        compose.onNodeWithText("Tune up", substring = true).assertIsDisplayed()
        capture("guitar")
        compose.onNodeWithText("E2").performClick()
        compose.runOnIdle { check(tuning.lock == 40) }
        compose.onNodeWithText("Pause").performClick()
        compose.onNodeWithText("Resume").assertExists()
    }

    @Test
    @Config(qualifiers = "el-rGR-w390dp-h820dp-xhdpi")
    fun greekChromatic() {
        compose.setContent {
            PitchyTheme(dark = false, dynamic = false) {
                TunerScreen(Tuning(), emptyList(), Reading(69, 0f, 440f), Input.LISTENING, {}, {})
            }
        }
        compose.onNodeWithText("Κουρδισμένο", substring = true).assertIsDisplayed()
        capture("greek")
    }
}
