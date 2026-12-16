package com.antigravity.pitchy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Stable indices into the native PRESETS table, in guitar_tunings order.
private val guitarPresets = listOf(1, 7, 8, 9, 10, 11, 12, 13)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TunerScreen(
    tuning: Tuning, strings: List<Int>, reading: Reading?, status: Input,
    onChange: (Tuning) -> Unit, onMic: () -> Unit, goal: Float? = null
) {
    var showPresets by remember { mutableStateOf(false) }
    var showReference by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val instruments = stringArrayResource(R.array.instruments)
    val guitarNames = stringArrayResource(R.array.guitar_tunings)
    val guitarIndex = guitarPresets.indexOf(tuning.preset)
    val guitar = guitarPresets.first()
    val presetTitle = if (guitarIndex > 0) "${instruments[guitar]} · ${guitarNames[guitarIndex]}"
        else instruments[tuning.preset]
    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            val space = ((maxHeight - 680.dp) / 6).coerceIn(0.dp, 32.dp)
            Column(Modifier.widthIn(max = 510.dp).fillMaxSize()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.fork), null,
                        Modifier.size(44.dp).background(colors.primaryContainer, CircleShape),
                        tint = colors.onPrimaryContainer)
                    Text("Pitchy", Modifier.padding(start = 10.dp), style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp)
                    Spacer(Modifier.weight(1f))
                    Surface(onClick = { showReference = true }, shape = CircleShape,
                        color = colors.surfaceContainerHigh) {
                        Text("A4 · ${tuning.reference} Hz", Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(20.dp + space / 2))
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(40.dp),
                    color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                    Column(Modifier.padding(vertical = 18.dp + space * .75f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(onClick = { showPresets = true }, shape = CircleShape,
                            color = colors.surface.copy(alpha = .62f), contentColor = colors.onPrimaryContainer) {
                            Row(Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(presetTitle, style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f, fill = false))
                                Spacer(Modifier.width(10.dp))
                                val ink = LocalContentColor.current
                                Canvas(Modifier.size(12.dp)) {
                                    drawLine(ink, Offset(0f, size.height * .3f), Offset(size.width / 2, size.height * .78f),
                                        2.dp.toPx(), StrokeCap.Round)
                                    drawLine(ink, Offset(size.width / 2, size.height * .78f), Offset(size.width, size.height * .3f),
                                        2.dp.toPx(), StrokeCap.Round)
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp + space))
                        Dial(tuning, reading, status, goal)
                    }
                }
                Spacer(Modifier.height(16.dp + space))
                Targets(tuning, strings, reading, onChange)
                Spacer(Modifier.height(22.dp))
                Spacer(Modifier.weight(1f))
                val listening = status == Input.LISTENING
                Button(onClick = onMic, modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)) {
                    val ink = LocalContentColor.current
                    Canvas(Modifier.size(22.dp)) {
                        val h = size.height
                        if (listening) {
                            for (x in listOf(.34f, .66f)) drawLine(ink, Offset(x*h, .2f*h),
                                Offset(x*h, .8f*h), h * .17f, StrokeCap.Round)
                        } else {
                            listOf(.20f, .54f, .84f, .44f, .22f).forEachIndexed { index, length ->
                                val x = (.1f + index * .2f) * h
                                drawLine(ink, Offset(x, (.5f - length/2)*h), Offset(x, (.5f + length/2)*h),
                                    h * .11f, StrokeCap.Round)
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(when (status) {
                        Input.READY -> R.string.start
                        Input.PAUSED -> R.string.resume
                        Input.DENIED -> R.string.enable
                        Input.FAILED -> R.string.retry
                        Input.LISTENING -> R.string.pause
                    }), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showPresets) {
        var expanded by remember { mutableStateOf(false) }
        val select: (Int) -> Unit = { preset ->
            onChange(tuning.copy(preset = preset, lock = -1))
            showPresets = false
        }
        ModalBottomSheet(onDismissRequest = { showPresets = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
                Text(stringResource(R.string.instrument), Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.headlineSmall)
                instruments.forEachIndexed { index, title ->
                    if (index == guitar) {
                        ListItem(
                            headlineContent = { Text(title) },
                            supportingContent = { if (!expanded && guitarIndex >= 0) Text(guitarNames[guitarIndex]) },
                            trailingContent = { Text(if (expanded) "−" else "+", fontSize = 22.sp) },
                            modifier = Modifier.clickable { expanded = !expanded }
                                .semantics { selected = guitarIndex >= 0 }.padding(horizontal = 8.dp)
                        )
                        AnimatedVisibility(visible = expanded) {
                            Column(Modifier.padding(start = 20.dp)) {
                                guitarPresets.forEachIndexed { i, preset ->
                                    PresetRow(guitarNames[i], preset, tuning.preset, select)
                                }
                            }
                        }
                    } else {
                        PresetRow(title, index, tuning.preset, select)
                    }
                }
            }
        }
    }
    if (showReference) {
        var hz by remember { mutableIntStateOf(tuning.reference) }
        AlertDialog(
            onDismissRequest = { showReference = false },
            title = { Text(stringResource(R.string.reference)) },
            text = {
                Column {
                    Text("A4 · $hz Hz", style = MaterialTheme.typography.headlineMedium)
                    Slider(hz.toFloat(), { hz = it.roundToInt() }, valueRange = 415f..466f, steps = 50)
                }
            },
            dismissButton = { TextButton({ hz = 440 }) { Text(stringResource(R.string.reset)) } },
            confirmButton = {
                TextButton({
                    onChange(tuning.copy(reference = hz))
                    showReference = false
                }) { Text(stringResource(R.string.done)) }
            }
        )
    }
}

@Composable
private fun PresetRow(title: String, preset: Int, current: Int, select: (Int) -> Unit) {
    val notes = remember(preset) { Tuner.strings(preset).joinToString("   ") { label(it) } }
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(if (preset == 0) stringResource(R.string.all_notes) else notes) },
        trailingContent = { RadioButton(selected = current == preset, onClick = null) },
        modifier = Modifier.clickable { select(preset) }.padding(horizontal = 8.dp)
    )
}

@Composable
private fun Targets(tuning: Tuning, strings: List<Int>, reading: Reading?, change: (Tuning) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val chromatic = strings.isEmpty()
    val auto = tuning.lock < 0
    val target = if (auto) reading?.target ?: 69 else tuning.lock
    val octave = (target / 12 - 1).coerceIn(1, 6)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(onClick = { change(tuning.copy(lock = -1)) }, shape = CircleShape,
            modifier = Modifier.semantics { selected = auto },
            color = if (auto) colors.primary else colors.surfaceContainerHigh) {
            Text((if (auto) "✓  " else "") + stringResource(R.string.auto),
                Modifier.padding(horizontal = 15.dp, vertical = 11.dp), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.weight(1f))
        if (chromatic) {
            val lower = stringResource(R.string.lower_octave)
            val higher = stringResource(R.string.higher_octave)
            IconButton({ change(tuning.copy(lock = octave * 12 + target % 12)) }, enabled = octave > 1,
                modifier = Modifier.semantics { contentDescription = lower }) { Text("−", fontSize = 22.sp) }
            Text(stringResource(R.string.octave, octave), style = MaterialTheme.typography.labelLarge)
            IconButton({ change(tuning.copy(lock = (octave + 2) * 12 + target % 12)) }, enabled = octave < 6,
                modifier = Modifier.semantics { contentDescription = higher }) { Text("+", fontSize = 22.sp) }
        } else {
            Text(stringResource(R.string.choose_string), style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(10.dp))
    val choices = if (chromatic) List(12) { (octave + 1) * 12 + it } else strings
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth < 308.dp && choices.size >= 6) 3 else 6
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            choices.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { note ->
                        val locked = tuning.lock == note
                        val detected = auto && note == reading?.target
                        val corner by animateDpAsState(if (locked) 26.dp else 15.dp,
                            tween(150), label = "string corner")
                        Surface(onClick = { change(tuning.copy(lock = if (locked) -1 else note)) },
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                                .semantics { selected = locked },
                            shape = RoundedCornerShape(corner),
                            color = when {
                                locked -> colors.primary
                                detected -> colors.primaryContainer
                                else -> colors.surfaceContainerHigh
                            }) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (chromatic) names[note % 12] else label(note),
                                    fontSize = 17.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewDial() {
    PitchyTheme(dynamic = false) {
        TunerScreen(Tuning(1), listOf(40,45,50,55,59,64), Reading(45, -8f, 109.5f),
            Input.LISTENING, {}, {})
    }
}
