package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricMedium
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class HoldEntryType(val label: String, val colorHex: Long) {
    DIRECT("Direct", 0xFF10B981),
    TEARDROP("Teardrop", 0xFFF59E0B),
    PARALLEL("Parallel", 0xFF38BDF8),
}

private data class HoldScenario(
    val radial: Int,          // Holding radial (outbound course), 1..360
    val rightTurns: Boolean,
    val aircraftHeading: Int, // Heading flying directly TO the fix, 1..360
) {
    val inboundCourse: Int get() = ((radial + 180 - 1) % 360) + 1
    val cardinal: String get() = when (radial) {
        in 338..360, in 1..22 -> "North"
        in 23..67 -> "Northeast"
        in 68..112 -> "East"
        in 113..157 -> "Southeast"
        in 158..202 -> "South"
        in 203..247 -> "Southwest"
        in 248..292 -> "West"
        else -> "Northwest"
    }

    /**
     * Exact AIM 5-3-8 heading-sector formula relative to the outbound holding radial.
     */
    val correctEntry: HoldEntryType
        get() {
            val offset = (aircraftHeading - radial + 360) % 360
            return if (rightTurns) {
                when {
                    offset in 290..359 -> HoldEntryType.TEARDROP
                    offset in 0..109 -> HoldEntryType.PARALLEL
                    else -> HoldEntryType.DIRECT
                }
            } else {
                when {
                    offset in 1..70 -> HoldEntryType.TEARDROP
                    offset == 0 || offset in 251..359 -> HoldEntryType.PARALLEL
                    else -> HoldEntryType.DIRECT
                }
            }
        }

    fun explanation(): String {
        val dir = if (rightTurns) "RIGHT" else "LEFT"
        val radialStr = radial.toString().padStart(3, '0')
        val inbStr = inboundCourse.toString().padStart(3, '0')
        val hdgStr = aircraftHeading.toString().padStart(3, '0')
        val teardropRange = if (rightTurns) {
            "${norm3(radial - 70)}–${norm3(radial)}"
        } else {
            "${norm3(radial)}–${norm3(radial + 70)}"
        }
        val parallelRange = if (rightTurns) {
            "${norm3(radial)}–${norm3(radial + 110)}"
        } else {
            "${norm3(radial - 110)}–${norm3(radial)}"
        }
        val directRange = if (rightTurns) {
            "${norm3(radial + 110)}–${norm3(radial + 290)}"
        } else {
            "${norm3(radial + 70)}–${norm3(radial + 250)}"
        }
        return "Hold on the $radialStr radial ($dir turns) → inbound $inbStr°. Heading sectors: Teardrop $teardropRange°, Parallel $parallelRange°, Direct $directRange°. Approaching on heading $hdgStr° falls in ${correctEntry.label}."
    }

    private fun norm3(deg: Int): String {
        val v = ((deg % 360) + 360) % 360
        return (if (v == 0) 360 else v).toString().padStart(3, '0')
    }
}

private fun randomHoldScenario(): HoldScenario {
    val radial = (Random.nextInt(1, 37)) * 10
    val rightTurns = Random.nextFloat() < 0.65f
    val heading = (Random.nextInt(1, 37)) * 10
    return HoldScenario(radial = radial, rightTurns = rightTurns, aircraftHeading = heading)
}

@Composable
fun HoldingTrainerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    BackHandler { onBack() }

    var scenario by remember { mutableStateOf(randomHoldScenario()) }
    var selectedEntry by remember { mutableStateOf<HoldEntryType?>(null) }
    var showSectors by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }

    val answered = selectedEntry != null
    val revealOverlay = answered || showSectors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("hold_trainer_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Holding Entry Trainer", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                Text("AIM 5-3-8 · Heading Indicator Method", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            IconButton(
                onClick = { showSectors = !showSectors },
                modifier = Modifier.testTag("hold_toggle_sectors"),
            ) {
                Icon(
                    imageVector = if (showSectors) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = if (showSectors) "Hide entry sectors" else "Show entry sectors",
                    tint = if (showSectors) cs.primary else cs.onSurfaceVariant,
                )
            }
        }

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 660.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Score strip + Clearance instruction
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = if (scenario.rightTurns) "RIGHT TURNS (STD)" else "LEFT TURNS (NON-STD)",
                                backgroundColor = if (scenario.rightTurns) cs.primaryContainer else ext.warningContainer,
                                contentColor = if (scenario.rightTurns) cs.onPrimaryContainer else ext.onWarningContainer,
                            )
                            Text(
                                text = if (totalCount == 0) "0/0" else "$correctCount/$totalCount (${(correctCount * 100) / totalCount}%)",
                                style = MonoMetricMedium,
                                color = if (totalCount > 0 && correctCount * 100 / totalCount >= 80) ext.success else cs.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "Hold ${scenario.cardinal} on the ${scenario.radial.toString().padStart(3, '0')} radial, ${if (scenario.rightTurns) "right" else "left"} turns. Approaching fix on heading ${scenario.aircraftHeading.toString().padStart(3, '0')}°.",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                        )
                        Text(
                            text = "Inbound course: ${scenario.inboundCourse.toString().padStart(3, '0')}° TO fix · Outbound radial: ${scenario.radial.toString().padStart(3, '0')}°",
                            style = MonoCodeStyle,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }

                // Live Heading Indicator + Sector Diagram
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.diagramCanvas),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ext.diagramGrid, RoundedCornerShape(22.dp)),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        HoldingCanvas(
                            scenario = scenario,
                            showSectors = revealOverlay,
                            canvasBg = ext.diagramCanvas,
                            gridColor = ext.diagramGrid,
                            textColor = ext.diagramText,
                            accentCyan = cs.primary,
                            modifier = Modifier.fillMaxWidth(0.86f).aspectRatio(1f),
                        )
                    }
                }

                if (revealOverlay) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        HoldEntryType.entries.forEach { entry ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(entry.colorHex), RoundedCornerShape(3.dp)),
                                )
                                Text(entry.label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Entry Answer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HoldEntryType.entries.forEach { entry ->
                        val isPicked = selectedEntry == entry
                        val isCorrect = entry == scenario.correctEntry
                        val bg = when {
                            answered && isCorrect -> ext.successContainer
                            answered && isPicked && !isCorrect -> ext.dangerContainer
                            else -> cs.surfaceContainer
                        }
                        val borderCol = when {
                            answered && isCorrect -> ext.success
                            answered && isPicked && !isCorrect -> ext.danger
                            else -> cs.outlineVariant
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            onClick = {
                                if (!answered) {
                                    selectedEntry = entry
                                    totalCount++
                                    if (entry == scenario.correctEntry) correctCount++
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .border(if (answered && (isCorrect || isPicked)) 1.5.dp else 1.dp, borderCol, RoundedCornerShape(14.dp))
                                .testTag("hold_choice_${entry.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = entry.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = when {
                                        answered && isCorrect -> ext.onSuccessContainer
                                        answered && isPicked && !isCorrect -> ext.onDangerContainer
                                        else -> cs.onSurface
                                    },
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = answered) {
                    val right = selectedEntry == scenario.correctEntry
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (right) ext.successContainer.copy(alpha = 0.45f) else cs.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (right) ext.success.copy(alpha = 0.45f) else cs.outlineVariant, RoundedCornerShape(16.dp)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (right) "CORRECT · ${scenario.correctEntry.label.uppercase()} ENTRY" else "RECOMMENDED · ${scenario.correctEntry.label.uppercase()} ENTRY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (right) ext.success else ext.warning,
                            )
                            Text(scenario.explanation(), style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { showSectors = !showSectors },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text(if (showSectors) "Hide Sectors" else "Hint: Sectors")
                    }
                    Button(
                        onClick = {
                            scenario = randomHoldScenario()
                            selectedEntry = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("hold_next_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Hold")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HoldingCanvas(
    scenario: HoldScenario,
    showSectors: Boolean,
    canvasBg: Color,
    gridColor: Color,
    textColor: Color,
    accentCyan: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.41f

        // AIM 5-3-8 entry sectors projected onto arrival-radial map space (heading + 180° -> Canvas angle + 90°)
        if (showSectors) {
            val sectorArcs = if (scenario.rightTurns) {
                listOf(
                    Triple(scenario.radial.toFloat() + 20f, 70f, Color(HoldEntryType.TEARDROP.colorHex)),
                    Triple(scenario.radial.toFloat() + 90f, 110f, Color(HoldEntryType.PARALLEL.colorHex)),
                    Triple(scenario.radial.toFloat() + 200f, 180f, Color(HoldEntryType.DIRECT.colorHex)),
                )
            } else {
                listOf(
                    Triple(scenario.radial.toFloat() + 90f, 70f, Color(HoldEntryType.TEARDROP.colorHex)),
                    Triple(scenario.radial.toFloat() - 20f, 110f, Color(HoldEntryType.PARALLEL.colorHex)),
                    Triple(scenario.radial.toFloat() + 160f, 180f, Color(HoldEntryType.DIRECT.colorHex)),
                )
            }
            sectorArcs.forEach { (startDeg, sweepDeg, color) ->
                drawArc(
                    color = color.copy(alpha = 0.22f),
                    startAngle = startDeg,
                    sweepAngle = sweepDeg,
                    useCenter = true,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = Size(radius * 2f, radius * 2f),
                )
            }
        }

        // Compass ring
        drawCircle(color = gridColor, radius = radius, center = Offset(cx, cy), style = Stroke(width = 3f))
        drawCircle(color = gridColor.copy(alpha = 0.5f), radius = radius * 0.55f, center = Offset(cx, cy), style = Stroke(width = 1.5f))

        // Compass ticks
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(220, 234, 241, 251)
            textSize = radius * 0.14f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
        }
        listOf(0 to "N", 90 to "E", 180 to "S", 270 to "W").forEach { (deg, label) ->
            val rad = Math.toRadians(deg - 90.0)
            val tx = cx + (radius * 1.13f * cos(rad)).toFloat()
            val ty = cy + (radius * 1.13f * sin(rad)).toFloat() + paint.textSize * 0.35f
            drawContext.canvas.nativeCanvas.drawText(label, tx, ty, paint)
        }

        // Draw holding racetrack extending along `scenario.radial` from center fix
        val outboundLen = radius * 0.68f
        val turnWidth = radius * 0.28f
        val sideSign = if (scenario.rightTurns) -1f else 1f
        rotate(degrees = scenario.radial.toFloat(), pivot = Offset(cx, cy)) {
            val trackPath = Path().apply {
                moveTo(cx, cy)
                lineTo(cx, cy - outboundLen)
                cubicTo(
                    cx, cy - outboundLen - turnWidth * 0.7f,
                    cx + sideSign * turnWidth, cy - outboundLen - turnWidth * 0.7f,
                    cx + sideSign * turnWidth, cy - outboundLen,
                )
                lineTo(cx + sideSign * turnWidth, cy)
                cubicTo(
                    cx + sideSign * turnWidth, cy + turnWidth * 0.7f,
                    cx, cy + turnWidth * 0.7f,
                    cx, cy,
                )
            }
            drawPath(trackPath, color = accentCyan, style = Stroke(width = 5f, cap = StrokeCap.Round))
            // Outbound dashed/highlighted leg arrow hint near center
            drawLine(
                color = accentCyan,
                start = Offset(cx + sideSign * turnWidth, cy - outboundLen * 0.6f),
                end = Offset(cx + sideSign * turnWidth - sideSign * 10f, cy - outboundLen * 0.48f),
                strokeWidth = 4f,
            )
            drawLine(
                color = accentCyan,
                start = Offset(cx + sideSign * turnWidth, cy - outboundLen * 0.6f),
                end = Offset(cx + sideSign * turnWidth + sideSign * 10f, cy - outboundLen * 0.48f),
                strokeWidth = 4f,
            )
        }

        // Center Fix (VOR Hexagon-dot)
        drawCircle(color = canvasBg, radius = 12f, center = Offset(cx, cy))
        drawCircle(color = textColor, radius = 9f, center = Offset(cx, cy), style = Stroke(width = 3f))
        drawCircle(color = accentCyan, radius = 3.5f, center = Offset(cx, cy))

        // Aircraft Heading Vector flying INTO the fix from reciprocal radial
        val arrivalRad = Math.toRadians((scenario.aircraftHeading + 180) - 90.0)
        val ax = cx + (radius * 0.86f * cos(arrivalRad)).toFloat()
        val ay = cy + (radius * 0.86f * sin(arrivalRad)).toFloat()
        drawLine(
            color = Color(0xFFFBBF24),
            start = Offset(ax, ay),
            end = Offset(cx, cy),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round,
        )
        rotate(degrees = scenario.aircraftHeading.toFloat(), pivot = Offset(ax, ay)) {
            val plane = Path().apply {
                moveTo(ax, ay - 16f)
                lineTo(ax - 12f, ay + 10f)
                lineTo(ax, ay + 4f)
                lineTo(ax + 12f, ay + 10f)
                close()
            }
            drawPath(plane, color = Color(0xFFFBBF24))
        }
    }
}
