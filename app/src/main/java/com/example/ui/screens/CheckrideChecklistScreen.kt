package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.seed.CheatSheetEntry
import com.example.data.seed.CheckrideChecklistBank
import com.example.data.seed.CheckrideChecklistItem
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle

private enum class CheckrideTab(val label: String) {
    CHECKLIST("ACS Checklist"),
    CHEAT_SHEET("Cheat-Sheet"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckrideChecklistScreen(
    checkedIds: Set<String>,
    onToggleItem: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var tab by remember { mutableStateOf(CheckrideTab.CHECKLIST) }
    var confirmReset by remember { mutableStateOf(false) }

    val allItems = CheckrideChecklistBank.items
    val doneCount = allItems.count { checkedIds.contains(it.id) }
    val progress = if (allItems.isEmpty()) 0f else doneCount.toFloat() / allItems.size

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Checkride Checklist?") },
            text = { Text("This clears all ticked FAA-S-ACS-8C items so you can run through a fresh sign-off pass.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetChecklist()
                    },
                ) {
                    Text("Reset", color = ext.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            },
        )
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("checkride_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = cs.onBackground,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Checkride Prep",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "FAA-S-ACS-8C checklist & memory aids",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                if (tab == CheckrideTab.CHECKLIST && doneCount > 0) {
                    IconButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.testTag("checkride_reset_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset checklist ticks",
                            tint = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            // Tab Switcher
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                CheckrideTab.entries.forEachIndexed { idx, item ->
                    SegmentedButton(
                        selected = tab == item,
                        onClick = { tab = item },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = CheckrideTab.entries.size,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("checkride_tab_${item.name.lowercase()}"),
                    ) {
                        Text(item.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (tab) {
                CheckrideTab.CHECKLIST -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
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
                                        Text(
                                            text = "ACS Readiness Sign-Off",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = cs.onSurface,
                                        )
                                        Text(
                                            text = "$doneCount / ${allItems.size}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (doneCount == allItems.size) ext.success else cs.primary,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = if (doneCount == allItems.size) ext.success else cs.primary,
                                        trackColor = cs.surfaceContainerHighest,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp),
                                    )
                                    Text(
                                        text = if (doneCount == allItems.size) {
                                            "All core ACS tasks checked off. Verify aircraft docs & current charts before flight."
                                        } else {
                                            "Tick off each area once you can brief it cleanly without notes."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        CheckrideChecklistBank.areas.forEach { area ->
                            val areaItems = allItems.filter { it.area == area }
                            val areaDone = areaItems.count { checkedIds.contains(it.id) }
                            item(key = "area_header_$area") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = area,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = cs.onBackground,
                                    )
                                    Text(
                                        text = "$areaDone/${areaItems.size}",
                                        style = MonoCodeStyle,
                                        color = if (areaDone == areaItems.size) ext.success else cs.onSurfaceVariant,
                                    )
                                }
                            }

                            items(areaItems, key = { it.id }) { item ->
                                ChecklistItemRow(
                                    item = item,
                                    checked = checkedIds.contains(item.id),
                                    onToggle = { onToggleItem(item.id) },
                                )
                            }
                        }
                    }
                }

                CheckrideTab.CHEAT_SHEET -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(CheckrideChecklistBank.cheatSheet, key = { it.id }) { entry ->
                            CheatSheetCard(entry = entry)
                        }
                        item {
                            Text(
                                text = "Quick-reference study summary only. Always verify current 14 CFRs, AIM, AF/D, and terminal procedures before flight.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistItemRow(
    item: CheckrideChecklistItem,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (checked) cs.surfaceContainerLow else cs.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (checked) ext.success.copy(alpha = 0.4f) else cs.outlineVariant,
                shape = RoundedCornerShape(16.dp),
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .testTag("acs_item_${item.id}"),
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = ext.success,
                    checkmarkColor = cs.surface,
                ),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusPill(
                        text = item.acsRef,
                        backgroundColor = cs.surfaceContainerHigh,
                        contentColor = if (checked) ext.success else cs.primary,
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        color = if (checked) cs.onSurfaceVariant else cs.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CheatSheetCard(entry: CheatSheetEntry) {
    val cs = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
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
                    text = entry.tag,
                    backgroundColor = cs.primaryContainer,
                    contentColor = cs.primary,
                )
                Text(
                    text = entry.citation,
                    style = MonoCodeStyle,
                    color = cs.onSurfaceVariant,
                )
            }
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface,
            )
            HorizontalDivider(color = cs.outlineVariant)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                entry.lines.forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurface,
                    )
                }
            }
        }
    }
}
