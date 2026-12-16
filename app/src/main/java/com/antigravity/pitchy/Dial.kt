package com.antigravity.pitchy

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

@Composable
internal fun PitchyTheme(
    dark: Boolean = isSystemInDarkTheme(),
    dynamic: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val scheme = when {
        dynamic && Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        dark -> darkColorScheme(
            primary = Color(0xFF92E2C2), onPrimary = Color(0xFF003828),
            primaryContainer = Color(0xFF114E3D), onPrimaryContainer = Color(0xFFB1F5D6),
            surface = Color(0xFF101512), onSurface = Color(0xFFE1E9E4),
            surfaceContainer = Color(0xFF202824), surfaceContainerHigh = Color(0xFF2C3530),
            onSurfaceVariant = Color(0xFFBECAC3), outline = Color(0xFF8A9891)
        )
        else -> lightColorScheme(
            primary = Color(0xFF006B52), onPrimary = Color.White,
            primaryContainer = Color(0xFFB1F5D6), onPrimaryContainer = Color(0xFF073F36),
            surface = Color(0xFFF5F9F4), onSurface = Color(0xFF151D19),
            surfaceContainer = Color(0xFFE8EFEA), surfaceContainerHigh = Color(0xFFDFE9E2),
            onSurfaceVariant = Color(0xFF414D47), outline = Color(0xFF707D76)
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

internal val names = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
internal fun label(note: Int) = names[note % 12] + (note / 12 - 1)

@Composable
internal fun Dial(tuning: Tuning, reading: Reading?, status: Input, goal: Float?) {
    val note = reading?.target ?: tuning.lock
    val ink = MaterialTheme.colorScheme.onPrimaryContainer
    val cents = reading?.cents ?: 0f
    val aligned = reading != null && abs(cents) <= 5f
    val position by animateFloatAsState(
        cents.coerceIn(-50f, 50f),
        spring(dampingRatio = 1f, stiffness = 1800f, visibilityThreshold = .1f),
        label = "cents"
    )
    val message = when (status) {
        Input.READY -> R.string.ready
        Input.DENIED -> R.string.denied
        Input.PAUSED -> R.string.paused
        Input.FAILED -> R.string.failed
        Input.LISTENING -> when {
            reading == null -> R.string.listening
            aligned -> R.string.in_tune
            cents < 0 -> R.string.flat
            else -> R.string.sharp
        }
    }
    Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp), contentAlignment = Alignment.TopCenter) {
        Row(Modifier.widthIn(max = 370.dp).fillMaxWidth().aspectRatio(2.45f).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text("♭", fontSize = 23.sp)
            Text("♯", fontSize = 23.sp)
        }
        Canvas(Modifier.widthIn(max = 370.dp).fillMaxWidth().aspectRatio(2.45f)) {
            val radius = size.width * 0.53f
            val center = Offset(size.width / 2f, radius + 9.dp.toPx())
            fun point(value: Float, r: Float): Offset {
                val angle = value * PI.toFloat() / 144
                return center + Offset(sin(angle), -cos(angle)) * r
            }
            for (i in -25..25) {
                val major = i % 5 == 0
                val accent = abs(i) <= 2
                val length = when {
                    i == 0 -> 0.18f
                    major -> 0.13f
                    else -> 0.072f
                }
                val tick = 2f * i
                drawLine(ink.copy(alpha = if (accent) 1f else if (major) .60f else .30f),
                    point(tick, radius), point(tick, radius * (1f - length)),
                    (if (accent) 3.5.dp else 2.dp).toPx(), StrokeCap.Round)
            }
            if (reading != null) {
                drawLine(ink, point(position, radius + 4.dp.toPx()), point(position, radius * .76f),
                    5.dp.toPx(), StrokeCap.Round)
                drawCircle(ink, 6.dp.toPx(), point(position, radius * .76f))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 64.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (note < 0) "–" else names[note % 12], fontSize = 92.sp,
                    lineHeight = 100.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-4).sp)
                if (note >= 0) Text((note / 12 - 1).toString(), fontSize = 32.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 26.dp))
            }
            val measurement = when {
                reading != null -> "%.1f Hz   ·   %+d cents".format(reading.hz, cents.roundToInt())
                goal != null -> stringResource(R.string.target, goal)
                else -> "– Hz"
            }
            Text(measurement, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            val prefix = when {
                reading == null -> ""
                aligned -> "✓  "
                cents < 0 -> "↑  "
                else -> "↓  "
            }
            Surface(shape = MaterialTheme.shapes.extraLarge,
                color = if (aligned) ink else ink.copy(alpha = .09f),
                contentColor = if (aligned) MaterialTheme.colorScheme.primaryContainer else ink) {
                Text(prefix + stringResource(message), Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
