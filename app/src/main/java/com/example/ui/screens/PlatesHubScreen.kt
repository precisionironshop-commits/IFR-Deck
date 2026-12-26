package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlateProgressEntity
import com.example.data.seed.PlateInteractiveData
import com.example.data.seed.PlateKind
import com.example.data.seed.ProcedurePlate
import com.example.data.seed.ProcedurePlateBank
import com.example.ui.AppDashboardState
import com.example.ui.PlateFilter
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricMedium

@Composable
fun PlatesHubScreen(
    state: AppDashboardState,
    onOpenPlate: (ProcedurePlate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var selectedFilter by rememberSaveable { mutableStateOf(PlateFilter.ALL) }

    val plates = when (selectedFilter) {
        PlateFilter.ALL -> ProcedurePlateBank.allPlates
        PlateFilter.APPROACHES -> ProcedurePlateBank.allPlates.filter {
            it.kind == PlateKind.ILS_APPROACH || it.kind == PlateKind.RNAV_APPROACH || it.kind == PlateKind.VOR_APPROACH
        }
        PlateFilter.PROCEDURES -> ProcedurePlateBank.allPlates.filter {
            it.kind == PlateKind.SID || it.kind == PlateKind.STAR
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize().background(cs.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "Procedure Plates",
                        style = MaterialTheme.typography.headlineLarge,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "Archived FAA d-TPP 2612 study charts · Training only · Not for navigation",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            // Summary Banner
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.primary.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PlateSummaryStat("Total Plates", "${ProcedurePlateBank.allPlates.size}", cs.primary)
                        PlateSummaryStat("Studied", "${state.platesStudiedCount}", cs.secondary)
                        PlateSummaryStat("Passed", "${state.platesPassedCount}/${ProcedurePlateBank.allPlates.size}", ext.success)
                    }
                }
            }

            // Filter chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlateFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("plate_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            items(plates, key = { it.id }) { plate ->
                val progress = state.plateProgress[plate.id]
                ProcedurePlateCard(
                    plate = plate,
                    progress = progress,
                    onClick = { onOpenPlate(plate) },
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                ) {
                    Text(
                        text = "8 bundled real FAA d-TPP (Cycle 2612) terminal charts plus an IFR Low Enroute L-14 diagram — offline study only, never for live navigation. Double-tap or expand fullscreen to zoom in on fine minimums.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PlateSummaryStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MonoMetricMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProcedurePlateCard(
    plate: ProcedurePlate,
    progress: PlateProgressEntity?,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    val icon = when (plate.kind) {
        PlateKind.ILS_APPROACH, PlateKind.RNAV_APPROACH, PlateKind.VOR_APPROACH -> Icons.Rounded.FlightLand
        PlateKind.SID -> Icons.Rounded.FlightTakeoff
        PlateKind.STAR -> Icons.Rounded.Navigation
    }
    val accent = when (plate.kind) {
        PlateKind.ILS_APPROACH -> cs.primary
        PlateKind.RNAV_APPROACH -> ext.success
        PlateKind.VOR_APPROACH -> ext.warning
        PlateKind.SID -> cs.secondary
        PlateKind.STAR -> ext.danger
    }

    val statusText: String
    val statusBg: Color
    val statusFg: Color
    when {
        progress != null && progress.attempts > 0 && progress.bestScorePercent >= 80 -> {
            statusText = "${progress.bestScorePercent}% PASS"
            statusBg = ext.successContainer
            statusFg = ext.onSuccessContainer
        }
        progress != null && progress.attempts > 0 -> {
            statusText = "BEST ${progress.bestScorePercent}%"
            statusBg = ext.warningContainer
            statusFg = ext.onWarningContainer
        }
        progress != null && progress.studiedAt > 0L -> {
            statusText = "STUDIED"
            statusBg = cs.primaryContainer
            statusFg = cs.onPrimaryContainer
        }
        else -> {
            statusText = "${PlateInteractiveData.tapFindTasks(plate).size} FIND"
            statusBg = cs.surfaceContainerHighest
            statusFg = cs.onSurfaceVariant
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cs.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("plate_card_${plate.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.14f)),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = plate.kind.label,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = plate.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                        )
                    }
                    Text(
                        text = "${plate.airportCode} · ${plate.airportName} · ${plate.kind.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = statusText,
                    backgroundColor = statusBg,
                    contentColor = statusFg,
                )
            }

            Text(
                text = plate.summary,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )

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
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Explore · Tap-to-Find · 5-step brief",
                        style = MonoCodeStyle,
                        color = cs.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Study plate",
                    tint = cs.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
