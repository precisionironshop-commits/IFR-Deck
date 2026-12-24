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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.seed.OralPrepBank
import com.example.data.seed.OralScenario
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme

@Composable
fun OralPrepScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var activeScenario by remember { mutableStateOf<OralScenario?>(null) }
    val revealedMap = remember { mutableStateMapOf<String, Boolean>() }

    BackHandler {
        if (activeScenario != null) activeScenario = null else onBack()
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
            IconButton(
                onClick = { if (activeScenario != null) activeScenario = null else onBack() },
                modifier = Modifier.testTag("oral_prep_back"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeScenario?.title ?: "DPE Oral Prep",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = activeScenario?.acsFocus ?: "Scenario-based checkride oral drills",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.weight(1f).fillMaxWidth()) {
            val scenario = activeScenario
            if (scenario == null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Read each briefing out loud and formulate your answer before revealing the model response and examiner follow-up trap.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }

                    itemsIndexed(OralPrepBank.scenarios) { idx, sc ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                            onClick = { activeScenario = sc },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
                                .testTag("oral_scenario_$idx"),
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
                                        text = sc.acsFocus,
                                        backgroundColor = cs.primaryContainer,
                                        contentColor = cs.onPrimaryContainer,
                                    )
                                    Text(
                                        text = "${sc.questions.size} oral prompts",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                                Text(sc.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                Text(sc.briefing, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 2)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
                            modifier = Modifier.fillMaxWidth().border(1.dp, cs.primary.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("SCENARIO BRIEFING", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = cs.primary)
                                Text(scenario.briefing, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                            }
                        }
                    }

                    itemsIndexed(scenario.questions) { qIdx, oq ->
                        val key = "${scenario.id}_$qIdx"
                        val isOpen = revealedMap[key] == true
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = cs.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { revealedMap[key] = !isOpen }
                                .testTag("oral_q_$qIdx"),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text(
                                        text = oq.prompt,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isOpen) "Hide answer" else "Reveal model answer",
                                        tint = cs.primary,
                                    )
                                }

                                if (!isOpen) {
                                    Text(
                                        text = "Tap to reveal model answer & DPE follow-up trap",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.primary,
                                    )
                                }

                                AnimatedVisibility(visible = isOpen) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ext.successContainer.copy(alpha = 0.5f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("MODEL ANSWER · ${oq.referenceTag}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ext.success)
                                                Text(oq.modelAnswer, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ext.warningContainer.copy(alpha = 0.55f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = oq.followUpTrap,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.onWarningContainer,
                                                modifier = Modifier.padding(12.dp),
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
}
