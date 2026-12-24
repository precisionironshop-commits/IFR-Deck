package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.seed.PlateHotspot
import com.example.data.seed.ProcedurePlate
import com.example.ui.components.InteractiveProcedurePlateView
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle

@Composable
fun PlateViewerScreen(
    plate: ProcedurePlate,
    bestScorePercent: Int?,
    onMarkStudied: (String) -> Unit,
    onStartQuiz: (ProcedurePlate, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    BackHandler { onBack() }

    LaunchedEffect(plate.id) {
        onMarkStudied(plate.id)
    }

    var nightPlate by remember { mutableStateOf(false) } // Default authentic paper chart look!
    var showHotspots by remember { mutableStateOf(true) }
    var blindQuizMode by remember { mutableStateOf(false) }
    var selectedHotspot by remember(plate.id) { mutableStateOf<PlateHotspot?>(plate.hotspots.firstOrNull()) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("plate_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to plates", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plate.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = "${plate.airportCode} · ${plate.kind.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = { showHotspots = !showHotspots },
                modifier = Modifier.testTag("plate_toggle_pins_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PinDrop,
                    contentDescription = if (showHotspots) "Hide callout pins" else "Show callout pins",
                    tint = if (showHotspots) cs.primary else cs.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = { nightPlate = !nightPlate },
                modifier = Modifier.testTag("plate_theme_toggle_button"),
            ) {
                Icon(
                    imageVector = if (nightPlate) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (nightPlate) "Switch to paper chart" else "Switch to night plate",
                    tint = cs.onBackground,
                )
            }
        }

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Interactive Plate Canvas
                InteractiveProcedurePlateView(
                    plate = plate,
                    nightMode = nightPlate,
                    scale = scale,
                    offsetX = offsetX,
                    offsetY = offsetY,
                    selectedHotspotId = selectedHotspot?.id,
                    showHotspots = showHotspots,
                    onTransform = { zoom, panX, panY ->
                        val nextScale = (scale * zoom).coerceIn(1f, 2.8f)
                        scale = nextScale
                        if (nextScale > 1.01f) {
                            val maxPan = (nextScale - 1f) * 320f
                            offsetX = (offsetX + panX).coerceIn(-maxPan, maxPan)
                            offsetY = (offsetY + panY).coerceIn(-maxPan * 1.3f, maxPan * 1.3f)
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    },
                    onSelectHotspot = { hs -> selectedHotspot = hs },
                )

                // Zoom Controls Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Pinch to zoom · Tap pins to inspect",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (scale < 1.5f) {
                                    scale = 1.65f
                                } else {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            },
                            modifier = Modifier.testTag("plate_zoom_button"),
                        ) {
                            Icon(
                                imageVector = if (scale > 1.05f) Icons.Rounded.RestartAlt else Icons.Rounded.ZoomIn,
                                contentDescription = if (scale > 1.05f) "Reset zoom" else "Zoom in",
                                tint = cs.primary,
                            )
                        }
                        Text(
                            text = "${String.format("%.1f", scale)}×",
                            style = MonoCodeStyle,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }

                // Hotspot Quick-Jump Chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    plate.hotspots.forEach { hs ->
                        FilterChip(
                            selected = selectedHotspot?.id == hs.id,
                            onClick = { selectedHotspot = hs },
                            label = { Text("${hs.badge}. ${hs.title.substringBefore(" (")}") },
                            modifier = Modifier.testTag("plate_chip_${hs.badge}"),
                        )
                    }
                }

                // Selected Hotspot Instructor Breakdown Card
                AnimatedVisibility(visible = selectedHotspot != null) {
                    selectedHotspot?.let { hs ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, cs.primary.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    StatusPill(
                                        text = "CALLOUT ${hs.badge}",
                                        backgroundColor = cs.primaryContainer,
                                        contentColor = cs.onPrimaryContainer,
                                    )
                                    Text(
                                        text = hs.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = cs.onSurface,
                                    )
                                }
                                Text(
                                    text = hs.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurface,
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.warningContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "TIP: ${hs.faaTip}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = ext.onWarningContainer,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Key Briefing Summary Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(16.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("QUICK BRIEF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = cs.primary)
                        Text(plate.minimumsLine, style = MonoCodeStyle, color = cs.onSurface)
                        Text(plate.missedLine, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        // Bottom CTA Bar
        Surface(
            color = cs.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().border(width = 1.dp, color = cs.outlineVariant),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Blind Quiz Mode",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = cs.onSurface,
                        )
                        Text(
                            text = "Disable plate-peek during the quiz",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = blindQuizMode,
                        onCheckedChange = {
                            blindQuizMode = it
                            if (it) showHotspots = false
                        },
                        modifier = Modifier.testTag("plate_blind_mode_switch"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(0.55f)) {
                        Text(
                            text = if (bestScorePercent != null && bestScorePercent > 0) "Best: $bestScorePercent%" else "Ready?",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if ((bestScorePercent ?: 0) >= 80) ext.success else cs.onSurface,
                        )
                        Text(
                            text = "${plate.questions.size} plate questions",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = { onStartQuiz(plate, blindQuizMode) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (blindQuizMode) ext.warning else cs.primary,
                            contentColor = cs.onPrimary,
                        ),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("plate_start_quiz_button"),
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (blindQuizMode) "Blind Quiz" else "Quiz This Plate", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
