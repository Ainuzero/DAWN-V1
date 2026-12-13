package com.dawn.studio.features.pianoroll

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawn.studio.model.MidiNote
import java.util.UUID
import kotlin.math.floor

enum class SnapGrid(val label: String, val ticks: Long) {
    QUARTER("1/4", 480L),
    EIGHTH("1/8", 240L),
    SIXTEENTH("1/16", 120L),
    THIRTY_SECOND("1/32", 60L),
    OFF("Off", 1L)
}

private val NOTE_NAMES = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

private fun isBlackKey(pitch: Int): Boolean {
    return when (pitch % 12) {
        1, 3, 6, 8, 10 -> true
        else -> false
    }
}

private fun pitchLabel(pitch: Int): String {
    val name = NOTE_NAMES[pitch % 12]
    val octave = (pitch / 12) - 1
    return "$name$octave"
}

@Composable
fun PianoRollScreen(
    notes: List<MidiNote>,
    onNotesChange: (List<MidiNote>) -> Unit,
    modifier: Modifier = Modifier,
    ppq: Long = 480L,
    totalBars: Int = 4,
    beatsPerBar: Int = 4,
    minPitch: Int = 48, // C3
    maxPitch: Int = 83  // B5
) {
    var selectedSnap by remember { mutableStateOf(SnapGrid.SIXTEENTH) }
    var defaultVelocity by remember { mutableIntStateOf(100) }

    val pitchCount = maxPitch - minPitch + 1
    val totalTicks = totalBars * beatsPerBar * ppq
    val rowHeight: Dp = 28.dp
    val keyColumnWidth: Dp = 56.dp
    val beatWidth: Dp = 80.dp

    val density = LocalDensity.current
    val rowHeightPx = with(density) { rowHeight.toPx() }
    val beatWidthPx = with(density) { beatWidth.toPx() }
    val pxPerTick = beatWidthPx / ppq.toFloat()

    val gridWidth = beatWidth * (totalBars * beatsPerBar)
    val gridHeight = rowHeight * pitchCount

    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121318))
    ) {
        // Top Toolbar: Snap-to-grid & Velocity controls
        Surface(
            color = Color(0xFF1C1E26),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Snap:",
                        color = Color(0xFFB0B4C0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    SnapGrid.entries.forEach { snap ->
                        FilterChip(
                            selected = selectedSnap == snap,
                            onClick = { selectedSnap = snap },
                            label = { Text(snap.label, fontSize = 12.sp) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Vel: $defaultVelocity",
                        color = Color(0xFFB0B4C0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(64.dp)
                    )
                    Slider(
                        value = defaultVelocity.toFloat(),
                        onValueChange = { defaultVelocity = it.toInt().coerceIn(1, 127) },
                        valueRange = 1f..127f,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${notes.size} notes",
                        color = Color(0xFF8E94A5),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        // Main Piano Roll: Pitch Keys + Beat Grid
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Left Pitch Key Column
            Column(
                modifier = Modifier
                    .width(keyColumnWidth)
                    .fillMaxHeight()
                    .verticalScroll(vScroll)
                    .background(Color(0xFF181A22))
            ) {
                for (pitch in maxPitch downTo minPitch) {
                    val black = isBlackKey(pitch)
                    val isC = pitch % 12 == 0
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight)
                            .background(if (black) Color(0xFF1F222D) else Color(0xFF2B2F3D))
                            .border(0.5.dp, Color(0xFF111217))
                            .padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = pitchLabel(pitch),
                            color = if (isC) Color(0xFF82B1FF) else Color(0xFFD0D4E0),
                            fontSize = 11.sp,
                            fontWeight = if (isC) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Scrollable Beat Grid & Notes Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(hScroll)
                    .verticalScroll(vScroll)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(gridWidth)
                        .height(gridHeight)
                        .pointerInput(notes, selectedSnap, defaultVelocity) {
                            detectTapGestures { offset ->
                                val rowIndex = floor(offset.y / rowHeightPx).toInt()
                                    .coerceIn(0, pitchCount - 1)
                                val tappedPitch = maxPitch - rowIndex
                                val tappedTick = (offset.x / pxPerTick).toLong()
                                    .coerceIn(0L, totalTicks - 1L)

                                // Check if user tapped an existing note -> remove it
                                val hitNote = notes.firstOrNull { note ->
                                    note.pitch == tappedPitch &&
                                        tappedTick >= note.startTick &&
                                        tappedTick < note.startTick + note.durationTicks
                                }

                                if (hitNote != null) {
                                    onNotesChange(notes.filterNot { it.noteId == hitNote.noteId })
                                } else {
                                    val snapTicks = selectedSnap.ticks
                                    val snappedStart = if (snapTicks > 1L) {
                                        (tappedTick / snapTicks) * snapTicks
                                    } else {
                                        tappedTick
                                    }
                                    val defaultDuration = if (snapTicks > 1L) snapTicks else ppq / 4
                                    val newNote = MidiNote(
                                        noteId = UUID.randomUUID().toString(),
                                        pitch = tappedPitch,
                                        startTick = snappedStart,
                                        durationTicks = defaultDuration,
                                        velocity = defaultVelocity
                                    )
                                    onNotesChange(notes + newNote)
                                }
                            }
                        }
                ) {
                    // 1. Pitch row backgrounds
                    for (i in 0 until pitchCount) {
                        val pitch = maxPitch - i
                        val y = i * rowHeightPx
                        val rowColor = if (isBlackKey(pitch)) Color(0xFF161820) else Color(0xFF1C1F2A)
                        drawRect(
                            color = rowColor,
                            topLeft = Offset(0f, y),
                            size = Size(size.width, rowHeightPx)
                        )
                        drawLine(
                            color = Color(0xFF262A38),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                    }

                    // 2. Vertical beat & snap grid lines
                    val totalBeats = totalBars * beatsPerBar
                    val snapTicks = selectedSnap.ticks.coerceAtLeast(60L)
                    var tick = 0L
                    while (tick <= totalTicks) {
                        val x = tick * pxPerTick
                        val isBar = tick % (beatsPerBar * ppq) == 0L
                        val isBeat = tick % ppq == 0L
                        val lineColor = when {
                            isBar -> Color(0xFF4A5168)
                            isBeat -> Color(0xFF323748)
                            else -> Color(0xFF232734)
                        }
                        val stroke = if (isBar) 2f else 1f
                        drawLine(
                            color = lineColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = stroke
                        )
                        tick += snapTicks
                    }

                    // 3. Render MidiNotes
                    notes.forEach { note ->
                        if (note.pitch in minPitch..maxPitch) {
                            val rowIndex = maxPitch - note.pitch
                            val x = note.startTick * pxPerTick
                            val y = rowIndex * rowHeightPx + 2f
                            val w = (note.durationTicks * pxPerTick).coerceAtLeast(6f)
                            val h = (rowHeightPx - 4f).coerceAtLeast(4f)
                            val alpha = (0.35f + (note.velocity / 127f) * 0.65f).coerceIn(0.35f, 1f)

                            drawRoundRect(
                                color = Color(0xFF4FC3F7).copy(alpha = alpha),
                                topLeft = Offset(x, y),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawRoundRect(
                                color = Color(0xFF81D4FA),
                                topLeft = Offset(x, y),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(6f, 6f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Velocity Lane
        Surface(
            color = Color(0xFF171920),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(keyColumnWidth)
                        .fillMaxHeight()
                        .border(0.5.dp, Color(0xFF252836))
                ) {
                    Text(
                        text = "VEL",
                        color = Color(0xFF8E94A5),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(hScroll)
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(gridWidth)
                            .fillMaxHeight()
                    ) {
                        notes.forEach { note ->
                            val x = note.startTick * pxPerTick
                            val barHeight = (note.velocity / 127f) * (size.height - 8f)
                            val topY = size.height - barHeight
                            drawRoundRect(
                                color = Color(0xFF4FC3F7),
                                topLeft = Offset(x, topY),
                                size = Size(8f, barHeight),
                                cornerRadius = CornerRadius(3f, 3f)
                            )
                        }
                    }
                }
            }
        }
    }
}
