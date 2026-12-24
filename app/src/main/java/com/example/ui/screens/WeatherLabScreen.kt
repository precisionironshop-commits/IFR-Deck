package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.seed.WeatherLabBank
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle

@Composable
fun WeatherLabScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    BackHandler { onBack() }

    val scenarios = WeatherLabBank.scenarios
    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<String, Int>() }
    val scenario = scenarios[currentIndex]
    val selected = answers[scenario.id]
    val answered = selected != null

    val totalCorrect = scenarios.count { s -> answers[s.id] == s.correctIndex }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("weather_lab_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("METAR / TAF & 1-2-3 Lab", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                Text("Scenario ${currentIndex + 1} of ${scenarios.size} · $totalCorrect/${answers.size} right", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / scenarios.size },
            color = cs.primary,
            trackColor = cs.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(5.dp),
        )

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = scenario.ruleBadge,
                        backgroundColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    )
                    StatusPill(
                        text = scenario.airportCode,
                        backgroundColor = cs.surfaceContainerHigh,
                        contentColor = cs.onSurface,
                    )
                }

                Text(scenario.title, style = MaterialTheme.typography.titleLarge, color = cs.onBackground)
                Text(
                    text = "${scenario.approachType} · ${scenario.etaLine}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )

                // Authentic dark terminal METAR/TAF strip
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.diagramCanvas),
                    modifier = Modifier.fillMaxWidth().border(1.dp, ext.diagramGrid, RoundedCornerShape(16.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("METAR", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = cs.primary)
                            Text(scenario.metar, style = MonoCodeStyle, color = ext.diagramText)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("TAF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ext.warning)
                            Text(scenario.taf, style = MonoCodeStyle, color = ext.diagramText)
                        }
                    }
                }

                Text(scenario.prompt, style = MaterialTheme.typography.titleMedium, color = cs.onBackground)

                val letters = listOf("A", "B", "C", "D")
                scenario.options.forEachIndexed { idx, opt ->
                    val isSelected = selected == idx
                    val isCorrect = idx == scenario.correctIndex
                    val bg = when {
                        answered && isCorrect -> ext.successContainer
                        answered && isSelected && !isCorrect -> ext.dangerContainer
                        else -> cs.surfaceContainer
                    }
                    val borderCol = when {
                        answered && isCorrect -> ext.success
                        answered && isSelected && !isCorrect -> ext.danger
                        else -> cs.outlineVariant
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(if (answered && (isCorrect || isSelected)) 1.5.dp else 1.dp, borderCol, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !answered) { answers[scenario.id] = idx }
                            .testTag("wx_lab_opt_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            answered && isCorrect -> ext.success
                                            answered && isSelected && !isCorrect -> ext.danger
                                            else -> cs.surfaceContainerHighest
                                        },
                                    ),
                            ) {
                                Text(
                                    text = letters[idx],
                                    style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                                    color = if (answered && (isCorrect || isSelected)) cs.onPrimary else cs.onSurfaceVariant,
                                )
                            }
                            Text(opt, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, modifier = Modifier.weight(1f))
                            if (answered && isCorrect) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = ext.success)
                            } else if (answered && isSelected && !isCorrect) {
                                Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = ext.danger)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = answered) {
                    val right = selected == scenario.correctIndex
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (right) ext.successContainer.copy(alpha = 0.45f) else cs.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (right) ext.success.copy(alpha = 0.45f) else cs.outlineVariant, RoundedCornerShape(16.dp)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (right) "CORRECT · ${scenario.referenceTag}" else "DEBRIEF · ${scenario.referenceTag}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (right) ext.success else cs.primary,
                            )
                            Text(scenario.explanation, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                        }
                    }
                }
            }
        }

        Surface(
            color = cs.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prev")
                }
                val isLast = currentIndex == scenarios.lastIndex
                Button(
                    onClick = {
                        if (isLast) {
                            currentIndex = 0
                            answers.clear()
                        } else {
                            currentIndex++
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("wx_lab_next"),
                ) {
                    Text(if (isLast) "Restart Lab" else "Next Scenario")
                    if (!isLast) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
