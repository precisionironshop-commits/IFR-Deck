package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.seed.EmergencyCategory
import com.example.data.seed.EmergencyScenario
import com.example.data.seed.EmergencyScenarioBank
import com.example.data.seed.ScenarioOption
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle

private data class DecisionLogEntry(
    val stageLabel: String,
    val chosenText: String,
    val wasOptimal: Boolean,
    val citation: String,
)

@Composable
fun EmergencyLabScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var activeScenario by remember { mutableStateOf<EmergencyScenario?>(null) }
    val completedScores = remember { mutableStateMapOf<String, Pair<Int, Int>>() }

    val scenario = activeScenario
    BackHandler {
        if (scenario != null) activeScenario = null else onBack()
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        if (scenario == null) {
            EmergencyHubContent(
                completedScores = completedScores,
                onSelectScenario = { activeScenario = it },
                onBack = onBack,
            )
        } else {
            EmergencyRunnerContent(
                scenario = scenario,
                onComplete = { optimal, total ->
                    val prev = completedScores[scenario.id]
                    if (prev == null || optimal >= prev.first) {
                        completedScores[scenario.id] = optimal to total
                    }
                },
                onExitToHub = { activeScenario = null },
            )
        }
    }
}

@Composable
private fun EmergencyHubContent(
    completedScores: Map<String, Pair<Int, Int>>,
    onSelectScenario: (EmergencyScenario) -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("emergency_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = cs.onBackground,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "IMC Failure Scenarios",
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onBackground,
                )
                Text(
                    text = "Lost comms (91.185) · Partial panel · Icing",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Decision-Tree Checkride Walkthroughs",
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                        )
                        Text(
                            text = "Read the live panel snapshot, commit to an action, and verify the exact FAA rule behind every step.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            items(EmergencyScenarioBank.scenarios, key = { it.id }) { item ->
                val score = completedScores[item.id]
                val accent = when (item.category) {
                    EmergencyCategory.LOST_COMMS -> cs.primary
                    EmergencyCategory.PARTIAL_PANEL -> ext.warning
                    EmergencyCategory.SYSTEMS -> ext.danger
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cs.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectScenario(item) }
                        .testTag("emergency_card_${item.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = item.category.label.uppercase(),
                                backgroundColor = accent.copy(alpha = 0.16f),
                                contentColor = accent,
                            )
                            Text(
                                text = if (score != null) "${score.first}/${score.second} optimal" else "${item.nodes.size} steps",
                                style = MonoCodeStyle,
                                color = if (score != null && score.first == score.second) ext.success else cs.onSurfaceVariant,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface,
                                )
                                Text(
                                    text = item.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open scenario",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyRunnerContent(
    scenario: EmergencyScenario,
    onComplete: (optimal: Int, total: Int) -> Unit,
    onExitToHub: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var currentNodeId by remember(scenario.id) { mutableStateOf(scenario.startNodeId) }
    var selectedOption by remember(scenario.id, currentNodeId) { mutableStateOf<ScenarioOption?>(null) }
    var showDebrief by remember(scenario.id) { mutableStateOf(false) }
    val log = remember(scenario.id) { mutableStateListOf<DecisionLogEntry>() }

    val node = scenario.nodes[currentNodeId]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onExitToHub,
                modifier = Modifier.testTag("emergency_runner_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to scenarios",
                    tint = cs.onBackground,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scenario.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = if (showDebrief) "Debrief Summary" else node?.stageLabel.orEmpty(),
                    style = MonoCodeStyle,
                    color = cs.primary,
                )
            }
        }

        if (showDebrief || node == null) {
            val optimalCount = log.count { it.wasOptimal }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (optimalCount == log.size) ext.success else ext.warning,
                                RoundedCornerShape(20.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Scenario Debrief",
                                style = MaterialTheme.typography.headlineSmall,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "$optimalCount of ${log.size} optimal calls",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (optimalCount == log.size) ext.success else ext.warning,
                            )
                            Text(
                                text = if (optimalCount == log.size) {
                                    "Clean regulatory execution through the full failure chain."
                                } else {
                                    "Review the highlighted citations below and run the scenario once more."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }
                }

                items(log) { entry ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (entry.wasOptimal) ext.success.copy(alpha = 0.45f) else ext.warning.copy(alpha = 0.45f),
                                RoundedCornerShape(16.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(entry.stageLabel, style = MonoCodeStyle, color = cs.primary)
                                Text(
                                    text = if (entry.wasOptimal) "OPTIMAL" else "REVIEW",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (entry.wasOptimal) ext.success else ext.warning,
                                )
                            }
                            Text(entry.chosenText, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                            Text(entry.citation, style = MonoCodeStyle, color = cs.onSurfaceVariant)
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                log.clear()
                                currentNodeId = scenario.startNodeId
                                selectedOption = null
                                showDebrief = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("emergency_retry_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                        Button(
                            onClick = onExitToHub,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("emergency_done_button"),
                        ) {
                            Text("All Scenarios")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Panel Snapshot Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "PANEL SNAPSHOT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.warning,
                            )
                            node.panelSnapshot.forEach { (k, v) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(k, style = MonoCodeStyle, color = cs.onSurfaceVariant)
                                    Text(v, style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold), color = cs.onSurface)
                                }
                            }
                        }
                    }
                }

                // Situation Prompt
                item {
                    Text(
                        text = node.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onBackground,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }

                // Action Choices
                items(node.options, key = { it.id }) { option ->
                    val chosen = selectedOption
                    val isSelected = chosen?.id == option.id
                    val borderColor = when {
                        chosen == null -> cs.outlineVariant
                        option.isOptimal -> ext.success
                        isSelected -> ext.warning
                        else -> cs.outlineVariant
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) cs.surfaceContainerHigh else cs.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = chosen == null) {
                                selectedOption = option
                                log.add(
                                    DecisionLogEntry(
                                        stageLabel = node.stageLabel,
                                        chosenText = option.text,
                                        wasOptimal = option.isOptimal,
                                        citation = option.citation,
                                    ),
                                )
                            }
                            .testTag("emergency_opt_${option.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = when {
                                    chosen == null -> Icons.Rounded.RadioButtonUnchecked
                                    option.isOptimal -> Icons.Rounded.CheckCircle
                                    isSelected -> Icons.Rounded.WarningAmber
                                    else -> Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = when {
                                    chosen == null -> cs.onSurfaceVariant
                                    option.isOptimal -> ext.success
                                    isSelected -> ext.warning
                                    else -> cs.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = option.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Feedback + Next Button
                item {
                    AnimatedVisibility(visible = selectedOption != null) {
                        selectedOption?.let { chosen ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (chosen.isOptimal) ext.success else ext.warning,
                                        RoundedCornerShape(18.dp),
                                    ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (chosen.isOptimal) "Optimal Action" else "Checkride Trap",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (chosen.isOptimal) ext.success else ext.warning,
                                        )
                                        Text(
                                            text = chosen.citation,
                                            style = MonoCodeStyle,
                                            color = cs.primary,
                                        )
                                    }
                                    HorizontalDivider(color = cs.outlineVariant)
                                    Text(
                                        text = chosen.feedback,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onSurface,
                                    )
                                    Button(
                                        onClick = {
                                            val next = chosen.nextNodeId
                                            if (next == null) {
                                                onComplete(log.count { it.wasOptimal }, log.size)
                                                showDebrief = true
                                            } else {
                                                currentNodeId = next
                                                selectedOption = null
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = cs.primary,
                                            contentColor = cs.onPrimary,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("emergency_continue_button"),
                                    ) {
                                        Text(if (chosen.nextNodeId == null) "View Debrief" else "Continue Scenario")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
