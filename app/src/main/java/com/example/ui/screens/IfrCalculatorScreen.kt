package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.tan

private enum class CalcTab(val label: String) {
    GLIDESLOPE("3° GS / Climb"),
    TIMER("FAF → MAP"),
    COLD_TEMP("Cold Temp"),
}

@Composable
fun IfrCalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf(CalcTab.GLIDESLOPE) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("calc_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("IFR Mental Math & E6B", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                Text("Offline cockpit quick-compute tools", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("calc_tab_${tab.name.lowercase()}"),
                        )
                    }
                }

                when (activeTab) {
                    CalcTab.GLIDESLOPE -> GlideslopeTab()
                    CalcTab.TIMER -> ApproachTimerTab()
                    CalcTab.COLD_TEMP -> ColdTempTab()
                }
            }
        }
    }
}

@Composable
private fun GlideslopeTab() {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var groundspeed by remember { mutableIntStateOf(90) }
    var gsAngle by remember { mutableFloatStateOf(3.0f) }
    var climbGradientFtNm by remember { mutableIntStateOf(300) }

    val exactDescentFpm = (groundspeed * tan(Math.toRadians(gsAngle.toDouble())) * 101.2686).roundToInt()
    val mentalRuleFpm = groundspeed * 5
    val climbFpm = ((climbGradientFtNm * groundspeed) / 60.0).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
            modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("DESCENT RATE (GLIDESLOPE)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = cs.primary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("$exactDescentFpm fpm", style = MonoMetricLarge, color = cs.onSurface)
                        Text("Exact at ${String.format(Locale.US, "%.1f", gsAngle)}° · $groundspeed kt GS", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("~$mentalRuleFpm fpm", style = MonoMetricMedium, color = ext.success)
                        Text("GS × 5 shortcut", style = MaterialTheme.typography.labelSmall, color = ext.success)
                    }
                }
                Text("Groundspeed: $groundspeed kt", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                Slider(value = groundspeed.toFloat(), onValueChange = { groundspeed = (it / 5).roundToInt() * 5 }, valueRange = 60f..180f)
                Text("Glidepath Angle: ${String.format(Locale.US, "%.1f", gsAngle)}°", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                Slider(value = gsAngle, onValueChange = { gsAngle = (it * 10).roundToInt() / 10f }, valueRange = 2.5f..4.5f)
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
            modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("REQUIRED CLIMB RATE (ODP / MISSED)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = cs.secondary)
                Text("$climbFpm fpm", style = MonoMetricLarge, color = cs.onSurface)
                Text("Formula: (ft/NM × GS) ÷ 60  ·  Std TERPS min = 200 ft/NM", style = MonoCodeStyle, color = cs.onSurfaceVariant)
                Text("Published Gradient: $climbGradientFtNm ft/NM", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                Slider(value = climbGradientFtNm.toFloat(), onValueChange = { climbGradientFtNm = (it / 10).roundToInt() * 10 }, valueRange = 200f..600f)
            }
        }
    }
}

@Composable
private fun ApproachTimerTab() {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var distanceNm by remember { mutableFloatStateOf(4.5f) }
    var groundspeed by remember { mutableIntStateOf(90) }
    var running by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }

    val targetSeconds = ((distanceNm / groundspeed.coerceAtLeast(1)) * 3600f).roundToInt()
    val targetFmt = String.format(Locale.US, "%d:%02d", targetSeconds / 60, targetSeconds % 60)
    val elapsedFmt = String.format(Locale.US, "%d:%02d", elapsedSec / 60, elapsedSec % 60)
    val remainingSec = (targetSeconds - elapsedSec).coerceAtLeast(0)
    val reachedMap = elapsedSec >= targetSeconds && targetSeconds > 0

    LaunchedEffect(running) {
        while (running) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
        modifier = Modifier.fillMaxWidth().border(1.dp, if (reachedMap) ext.danger else cs.outlineVariant, RoundedCornerShape(20.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("FAF → MAP TIMING", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = cs.primary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(elapsedFmt, style = MonoMetricLarge, color = if (reachedMap) ext.danger else cs.onSurface)
                    Text(if (reachedMap) "MAP TIME EXPIRED" else "Remaining: ${remainingSec / 60}:${String.format(Locale.US, "%02d", remainingSec % 60)}", style = MaterialTheme.typography.bodySmall, color = if (reachedMap) ext.danger else cs.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(targetFmt, style = MonoMetricMedium, color = ext.success)
                    Text("Target time", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { running = !running },
                    colors = ButtonDefaults.buttonColors(containerColor = if (running) ext.warning else cs.primary, contentColor = cs.onPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("faf_timer_toggle"),
                ) {
                    Text(if (running) "Pause" else "Start Timer")
                }
                OutlinedButton(
                    onClick = {
                        running = false
                        elapsedSec = 0
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("faf_timer_reset"),
                ) {
                    Text("Reset")
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text("Distance FAF to MAP: ${String.format(Locale.US, "%.1f", distanceNm)} NM", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Slider(value = distanceNm, onValueChange = { distanceNm = (it * 10).roundToInt() / 10f }, valueRange = 1.0f..10.0f)
            Text("Groundspeed: $groundspeed kt", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Slider(value = groundspeed.toFloat(), onValueChange = { groundspeed = (it / 5).roundToInt() * 5 }, valueRange = 60f..160f)
        }
    }
}

@Composable
private fun ColdTempTab() {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var tempC by remember { mutableIntStateOf(-20) }
    var heightAboveAirportFt by remember { mutableIntStateOf(1000) }
    var publishedAltFt by remember { mutableIntStateOf(2000) }

    // ICAO / AIM Table 7-3-1 values at 1,000 ft HAA:
    // 0°C -> 60 ft, -10°C -> 100 ft, -20°C -> 140 ft, -30°C -> 190 ft, -40°C -> 240 ft
    val addPer1000 = when {
        tempC >= 0 -> ((15 - tempC).coerceAtLeast(0)) * 4.0
        tempC >= -10 -> 60.0 + (-tempC / 10.0) * 40.0
        tempC >= -20 -> 100.0 + ((-tempC - 10) / 10.0) * 40.0
        tempC >= -30 -> 140.0 + ((-tempC - 20) / 10.0) * 50.0
        else -> 190.0 + ((-tempC - 30) / 10.0) * 50.0
    }
    val rawCorrection = addPer1000 * (heightAboveAirportFt / 1000.0)
    // Round up to nearest 10 ft for conservative cockpit buffer
    val correctionFt = (ceil(rawCorrection / 10.0).toInt() * 10).coerceAtLeast(0)
    val correctedAltFt = publishedAltFt + correctionFt

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
        modifier = Modifier.fillMaxWidth().border(1.dp, ext.warning.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("AIM 7-3-1 COLD-TEMP CORRECTION", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ext.warning)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Column {
                    Text("+$correctionFt ft", style = MonoMetricLarge, color = ext.warning)
                    Text("Add to published altitude", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$correctedAltFt ft", style = MonoMetricMedium, color = cs.primary)
                    Text("Corrected MSL", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }

            Text("Airport Surface Temp: ${tempC}°C", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Slider(value = tempC.toFloat(), onValueChange = { tempC = it.roundToInt() }, valueRange = -40f..15f)
            Text("Height Above Airport (HAA): $heightAboveAirportFt ft", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Slider(value = heightAboveAirportFt.toFloat(), onValueChange = { heightAboveAirportFt = (it / 100).roundToInt() * 100 }, valueRange = 200f..5000f)
            Text("Published Fix / MDA / DA: $publishedAltFt ft MSL", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Slider(value = publishedAltFt.toFloat(), onValueChange = { publishedAltFt = (it / 100).roundToInt() * 100 }, valueRange = 400f..8000f)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = cs.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Always advise ATC when adding a cold-temperature correction to any affected approach segment EXCEPT the final approach segment (AIM 7-3-4). Reference official Cold Temperature Airports in the TPP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}
