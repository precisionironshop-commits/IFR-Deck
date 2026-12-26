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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private enum class NavSimMode(val label: String) {
    VOR("VOR"),
    LOCALIZER("LOC Front"),
    BACK_COURSE("LOC BC"),
}

@Composable
fun VorSimulatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    BackHandler { onBack() }

    var mode by remember { mutableStateOf(NavSimMode.VOR) }
    var obsDeg by remember { mutableIntStateOf(360) }
    var aircraftRadial by remember { mutableIntStateOf(180) } // Aircraft position FROM station
    var aircraftHeading by remember { mutableIntStateOf(360) }
    var hidePosition by remember { mutableStateOf(false) }

    val locFrontCourse = 270 // Front course = 270 inbound toward runway (station at west end)

    // Angle math
    // For VOR: angle difference between aircraft radial and OBS
    val signedDiffFromObs = when (mode) {
        NavSimMode.VOR -> signedAngleDeg(aircraftRadial, obsDeg)
        NavSimMode.LOCALIZER -> signedAngleDeg(aircraftRadial, (locFrontCourse + 180) % 360)
        NavSimMode.BACK_COURSE -> signedAngleDeg(aircraftRadial, locFrontCourse)
    }

    // TO / FROM flag
    val isFrom = when (mode) {
        NavSimMode.VOR -> abs(signedDiffFromObs) < 88f
        else -> false
    }
    val isOff = when (mode) {
        NavSimMode.VOR -> abs(signedDiffFromObs) in 88f..92f
        else -> false
    }

    // Needle deflection (-1f = full left, +1f = full right)
    // Standing looking along OBS: if aircraft is to the LEFT of desired course, needle deflects RIGHT.
    val rawNeedleDeflection = when (mode) {
        NavSimMode.VOR -> {
            // If TO side (near reciprocal), flip left/right sign to point TO the selected course line
            val fullScale = 10f
            val effectiveRadialDiff = signedAngleDeg(obsDeg, aircraftRadial)
            val norm = if (abs(signedDiffFromObs) <= 90f) {
                (effectiveRadialDiff / fullScale)
            } else {
                (-signedAngleDeg((obsDeg + 180) % 360, aircraftRadial) / fullScale)
            }
            norm.coerceIn(-1f, 1f)
        }
        NavSimMode.LOCALIZER -> {
            // Localizer full-scale is 2.5 deg (use 12 deg exaggerated visual scale for easy slider practice)
            (signedAngleDeg(aircraftRadial, (locFrontCourse + 180) % 360) / 12f).coerceIn(-1f, 1f)
        }
        NavSimMode.BACK_COURSE -> {
            // On a traditional VOR/CDI head, localizer BC senses relative to the FRONT course (270°).
            // Flying inbound on 090° opposite the 270° front course gives REVERSE sensing!
            (-signedAngleDeg(aircraftRadial, locFrontCourse) / 12f).coerceIn(-1f, 1f)
        }
    }

    val reverseSensing = when (mode) {
        NavSimMode.VOR -> abs(signedAngleDeg(aircraftHeading, obsDeg)) > 95f
        NavSimMode.LOCALIZER -> abs(signedAngleDeg(aircraftHeading, locFrontCourse)) > 95f
        NavSimMode.BACK_COURSE -> abs(signedAngleDeg(aircraftHeading, (locFrontCourse + 180) % 360)) <= 85f
    }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("vor_sim_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("VOR / LOC / BC Simulator", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                Text("Live OBS, CDI needle & reverse sensing", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
        }

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 660.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Mode Selector
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NavSimMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = {
                                mode = m
                                if (m == NavSimMode.LOCALIZER) {
                                    obsDeg = locFrontCourse
                                    aircraftRadial = 90
                                    aircraftHeading = locFrontCourse
                                } else if (m == NavSimMode.BACK_COURSE) {
                                    obsDeg = locFrontCourse
                                    aircraftRadial = 270
                                    aircraftHeading = 90
                                }
                            },
                            label = { Text(m.label) },
                            modifier = Modifier.testTag("vor_mode_${m.name.lowercase()}"),
                        )
                    }
                }

                // Dual Instrument Card: CDI Dial + Top-Down Station Map
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.diagramCanvas),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, ext.diagramGrid, RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("CDI HEAD", style = MaterialTheme.typography.labelSmall, color = ext.diagramMuted)
                            CdiCanvas(
                                mode = mode,
                                obsDeg = obsDeg,
                                deflection = rawNeedleDeflection,
                                isFrom = isFrom,
                                isOff = isOff,
                                accent = cs.primary,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            )
                            Text(
                                text = "OBS ${obsDeg.toString().padStart(3, '0')}°",
                                style = MonoMetricMedium,
                                color = ext.diagramText,
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.diagramCanvas),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, ext.diagramGrid, RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(if (hidePosition) "HIDDEN (QUIZ)" else "TOP-DOWN", style = MaterialTheme.typography.labelSmall, color = ext.diagramMuted)
                            StationMapCanvas(
                                mode = mode,
                                obsDeg = obsDeg,
                                locFrontCourse = locFrontCourse,
                                aircraftRadial = aircraftRadial,
                                aircraftHeading = aircraftHeading,
                                hideAircraft = hidePosition,
                                accent = cs.primary,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            )
                            Text(
                                text = if (hidePosition) "R-???" else "R-${aircraftRadial.toString().padStart(3, '0')}°",
                                style = MonoMetricMedium,
                                color = ext.diagramText,
                            )
                        }
                    }
                }

                // Reverse Sensing Banner
                AnimatedVisibility(visible = reverseSensing) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.warningContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (mode == NavSimMode.BACK_COURSE) {
                                "REVERSE SENSING — Standard CDI reads backwards on a Back Course. Fly AWAY from the needle (or steer toward the needle on an HSI set to the front course)."
                            } else {
                                "REVERSE SENSING — Aircraft heading (${aircraftHeading.toString().padStart(3, '0')}°) is opposite the selected course (${obsDeg.toString().padStart(3, '0')}°). Needle commands are reversed."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = ext.onWarningContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                // Controls Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (mode == NavSimMode.VOR) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("OBS Selector (${obsDeg.toString().padStart(3, '0')}°)", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Row {
                                    IconButton(onClick = { obsDeg = ((obsDeg - 5 + 360) % 360).let { if (it == 0) 360 else it } }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "OBS minus 5 degrees", tint = cs.primary)
                                    }
                                    IconButton(onClick = { obsDeg = ((obsDeg + 5) % 360).let { if (it == 0) 360 else it } }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "OBS plus 5 degrees", tint = cs.primary)
                                    }
                                }
                            }
                            Slider(
                                value = obsDeg.toFloat(),
                                onValueChange = { obsDeg = it.toInt().coerceIn(1, 360) },
                                valueRange = 1f..360f,
                            )
                        } else {
                            StatusPill(
                                text = if (mode == NavSimMode.LOCALIZER) "FIXED LOC FRONT COURSE 270°" else "LOC BACK COURSE 090° (FRONT 270°)",
                                backgroundColor = cs.primaryContainer,
                                contentColor = cs.onPrimaryContainer,
                            )
                            Text(
                                text = "Visual scale widened to ±12° full-scale for slider control (real LOC ≈ ±2.5° full-scale, 0.5°/dot).",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }

                        Text("Aircraft Radial FROM Station: ${aircraftRadial.toString().padStart(3, '0')}°", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Slider(
                            value = aircraftRadial.toFloat(),
                            onValueChange = { aircraftRadial = it.toInt().coerceIn(1, 360) },
                            valueRange = 1f..360f,
                        )

                        Text("Aircraft Heading: ${aircraftHeading.toString().padStart(3, '0')}°", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Slider(
                            value = aircraftHeading.toFloat(),
                            onValueChange = { aircraftHeading = it.toInt().coerceIn(1, 360) },
                            valueRange = 1f..360f,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Quiz Me (Hide Position)", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text("Practice reading only the CDI head", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                            Switch(checked = hidePosition, onCheckedChange = { hidePosition = it })
                        }
                    }
                }

                // Readout summary
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cs.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp)),
                ) {
                    val needleTxt = when {
                        abs(rawNeedleDeflection) < 0.08f -> "CENTERED"
                        rawNeedleDeflection > 0 -> "RIGHT (${String.format("%.1f", abs(rawNeedleDeflection) * 5)} dots)"
                        else -> "LEFT (${String.format("%.1f", abs(rawNeedleDeflection) * 5)} dots)"
                    }
                    val flagTxt = if (mode != NavSimMode.VOR) "LOC" else if (isOff) "OFF / ABEAM" else if (isFrom) "FROM" else "TO"
                    Text(
                        text = "FLAG: $flagTxt  ·  CDI: $needleTxt  ·  ${if (reverseSensing) "REVERSE" else "NORMAL"}",
                        style = MonoCodeStyle,
                        color = cs.onSurface,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}

private fun signedAngleDeg(from: Int, to: Int): Float {
    var diff = ((from - to) % 360).toFloat()
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return diff
}

@Composable
private fun CdiCanvas(
    mode: NavSimMode,
    obsDeg: Int,
    deflection: Float,
    isFrom: Boolean,
    isOff: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.43f

        drawCircle(color = Color(0xFF1F324E), radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))
        drawCircle(color = Color(0xFF101D31), radius = r - 2f, center = Offset(cx, cy))

        // 5 dots left & right
        val dotSpan = r * 0.62f
        for (i in -5..5) {
            val dx = cx + (i / 5f) * dotSpan
            if (i == 0) {
                drawCircle(color = Color(0xFFEAF1FB), radius = 8f, center = Offset(dx, cy), style = Stroke(width = 2.5f))
            } else {
                drawCircle(color = Color(0xFF839AB9), radius = 3.5f, center = Offset(dx, cy))
            }
        }

        // TO/FROM Flag
        if (mode == NavSimMode.VOR) {
            val flagY = if (isFrom) cy + r * 0.36f else cy - r * 0.36f
            if (isOff) {
                drawRect(color = Color(0xFFEF4444), topLeft = Offset(cx - 14f, cy - 22f), size = androidx.compose.ui.geometry.Size(28f, 16f))
            } else {
                val tri = Path().apply {
                    if (isFrom) {
                        moveTo(cx, flagY + 12f)
                        lineTo(cx - 10f, flagY - 6f)
                        lineTo(cx + 10f, flagY - 6f)
                    } else {
                        moveTo(cx, flagY - 12f)
                        lineTo(cx - 10f, flagY + 6f)
                        lineTo(cx + 10f, flagY + 6f)
                    }
                    close()
                }
                drawPath(tri, color = Color(0xFF10B981))
            }
        }

        // CDI Needle
        val nx = cx + deflection * dotSpan
        drawLine(
            color = accent,
            start = Offset(nx, cy - r * 0.72f),
            end = Offset(nx, cy + r * 0.72f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )

        // Small cardinal ticks
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.rgb(234, 241, 251)
            textSize = r * 0.16f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
        }
        drawContext.canvas.nativeCanvas.drawText(
            obsDeg.toString().padStart(3, '0'),
            cx,
            cy - r * 0.78f,
            paint,
        )
    }
}

@Composable
private fun StationMapCanvas(
    mode: NavSimMode,
    obsDeg: Int,
    locFrontCourse: Int,
    aircraftRadial: Int,
    aircraftHeading: Int,
    hideAircraft: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.43f

        drawCircle(color = Color(0xFF1F324E), radius = r, center = Offset(cx, cy), style = Stroke(width = 2f))

        // Course Line
        val courseAngle = if (mode == NavSimMode.VOR) obsDeg.toFloat() else locFrontCourse.toFloat()
        rotate(degrees = courseAngle, pivot = Offset(cx, cy)) {
            drawLine(color = accent.copy(alpha = 0.75f), start = Offset(cx, cy - r * 0.92f), end = Offset(cx, cy + r * 0.92f), strokeWidth = 3f)
        }

        // Station symbol
        drawCircle(color = Color(0xFFEAF1FB), radius = 7f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
        drawCircle(color = accent, radius = 3f, center = Offset(cx, cy))

        if (!hideAircraft) {
            val rad = Math.toRadians(aircraftRadial - 90.0)
            val ax = cx + (r * 0.65f * cos(rad)).toFloat()
            val ay = cy + (r * 0.65f * sin(rad)).toFloat()
            rotate(degrees = aircraftHeading.toFloat(), pivot = Offset(ax, ay)) {
                val plane = Path().apply {
                    moveTo(ax, ay - 12f)
                    lineTo(ax - 9f, ay + 8f)
                    lineTo(ax, ay + 3f)
                    lineTo(ax + 9f, ay + 8f)
                    close()
                }
                drawPath(plane, color = Color(0xFFFBBF24))
            }
        }
    }
}
