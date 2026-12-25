package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.seed.ClearanceLabBank
import com.example.data.seed.ClearanceType
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle

@Composable
fun ClearanceLabScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var filter by remember { mutableStateOf(ClearanceType.ALL) }
    val filtered = remember(filter) {
        if (filter == ClearanceType.ALL) ClearanceLabBank.scenarios
        else ClearanceLabBank.scenarios.filter { it.type == filter }
    }

    var index by remember(filter) { mutableIntStateOf(0) }
    val safeIndex = index.coerceIn(0, (filtered.size - 1).coerceAtLeast(0))
    val scenario = filtered[safeIndex]

    var hideTransmission by remember(scenario.id) { mutableStateOf(false) }
    var scratchpad by remember(scenario.id) { mutableStateOf("") }
    var checked by remember(scenario.id) { mutableStateOf(false) }
    var showAnswer by remember(scenario.id) { mutableStateOf(false) }
    val inputs = remember(scenario.id) { mutableStateMapOf<String, String>() }

    val matchResults = remember(scenario.id, checked, inputs.toMap()) {
        if (!checked) emptyMap()
        else scenario.fields.associate { field ->
            field.key to ClearanceLabBank.isFieldMatch(field, inputs[field.key].orEmpty())
        }
    }
    val correctCount = matchResults.values.count { it }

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
                    modifier = Modifier.testTag("clearance_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = cs.onBackground,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Clearance Copy Lab",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "CRAFT · Amended routings · Holds",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${safeIndex + 1}/${filtered.size}",
                    style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                    color = cs.primary,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }

            // Filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ClearanceType.entries) { type ->
                    FilterChip(
                        selected = filter == type,
                        onClick = { filter = type },
                        label = { Text(type.label) },
                        modifier = Modifier.testTag("clearance_filter_${type.name.lowercase()}"),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // ATC Transmission Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Radio,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = scenario.facility,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.primary,
                                    )
                                }
                                StatusPill(
                                    text = scenario.type.label,
                                    backgroundColor = cs.primaryContainer,
                                    contentColor = cs.primary,
                                )
                            }

                            Text(
                                text = scenario.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "${scenario.callsign} · ${scenario.context}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )

                            HorizontalDivider(color = cs.outlineVariant)

                            if (hideTransmission) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cs.surfaceContainerHighest,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "Transmission hidden — work from your kneeboard scratchpad below.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cs.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "\"${scenario.atcTransmission}\"",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = cs.onSurface,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                TextButton(
                                    onClick = { hideTransmission = !hideTransmission },
                                    modifier = Modifier.testTag("clearance_toggle_hide"),
                                ) {
                                    Icon(
                                        imageVector = if (hideTransmission) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (hideTransmission) "Show Transmission" else "Hide for Blind Copy")
                                }
                            }
                        }
                    }
                }

                // Kneeboard Scratchpad
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    tint = cs.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Kneeboard Scratchpad (Optional Shorthand)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cs.onSurface,
                                )
                            }
                            OutlinedTextField(
                                value = scratchpad,
                                onValueChange = { scratchpad = it },
                                placeholder = {
                                    Text(
                                        text = "Jot shorthand fast (e.g. KSMF AF 7/9-10 126.3 4217)",
                                        style = MonoCodeStyle,
                                    )
                                },
                                textStyle = MonoCodeStyle.copy(color = cs.onSurface),
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clearance_scratchpad_input"),
                            )
                        }
                    }
                }

                // Ordered Readback Builder
                item {
                    Text(
                        text = "Readback Elements (In Order)",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onBackground,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(scenario.fields, key = { "${scenario.id}_${it.key}" }) { field ->
                    val result = matchResults[field.key]
                    val borderColor = when (result) {
                        true -> ext.success
                        false -> ext.warning
                        null -> cs.outlineVariant
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = field.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cs.onSurface,
                                )
                                if (result != null) {
                                    Icon(
                                        imageVector = if (result) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                        contentDescription = if (result) "Matched" else "Check value",
                                        tint = if (result) ext.success else ext.warning,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = inputs[field.key].orEmpty(),
                                onValueChange = {
                                    inputs[field.key] = it
                                    if (checked) checked = false
                                },
                                placeholder = { Text(field.placeholder) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clearance_field_${field.key}"),
                            )
                            AnimatedVisibility(visible = showAnswer || result == false) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Expected: ${field.expected}",
                                        style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                                        color = if (result == true) ext.success else cs.primary,
                                    )
                                    Text(
                                        text = field.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Action Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                checked = true
                                showAnswer = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("clearance_check_button"),
                        ) {
                            Text("Check Readback")
                        }
                        OutlinedButton(
                            onClick = { showAnswer = !showAnswer },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("clearance_reveal_button"),
                        ) {
                            Text(if (showAnswer) "Hide Key" else "Reveal")
                        }
                    }
                }

                // Score & Proper Readback Card
                item {
                    AnimatedVisibility(visible = checked || showAnswer) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (checked && correctCount == scenario.fields.size) ext.success else cs.outlineVariant,
                                    RoundedCornerShape(18.dp),
                                ),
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
                                        text = if (checked) {
                                            "Readback Check: $correctCount / ${scenario.fields.size}"
                                        } else {
                                            "Standard Readback"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (checked && correctCount == scenario.fields.size) ext.success else cs.onSurface,
                                    )
                                    Text(
                                        text = scenario.reference,
                                        style = MonoCodeStyle,
                                        color = cs.primary,
                                    )
                                }
                                Text(
                                    text = "\"${scenario.properReadback}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurface,
                                )
                                HorizontalDivider(color = cs.outlineVariant)
                                Text(
                                    text = "Checkride Note: ${scenario.trapTip}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Bar
            Surface(
                color = cs.surfaceContainer,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, cs.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    OutlinedButton(
                        onClick = { index = (safeIndex - 1).coerceAtLeast(0) },
                        enabled = safeIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clearance_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Prev")
                    }
                    Button(
                        onClick = {
                            index = if (safeIndex < filtered.lastIndex) safeIndex + 1 else 0
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clearance_next_button"),
                    ) {
                        Text(if (safeIndex < filtered.lastIndex) "Next Clearance" else "Start Over")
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
