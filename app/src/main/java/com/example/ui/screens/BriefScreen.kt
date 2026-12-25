package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.seed.CheckrideChecklistBank
import com.example.data.seed.IfrCategory
import com.example.data.seed.ProcedurePlateBank
import com.example.ui.AppDashboardState
import com.example.ui.CategoryStats
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.OfflineReadyBadge
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.HeroTextPrimary
import com.example.ui.theme.HeroTextSecondary
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.ScrimDark
import com.example.ui.theme.ScrimTransparent

@Composable
fun BriefScreen(
    state: AppDashboardState,
    onStartQuick10: () -> Unit,
    onStartMockExam: () -> Unit,
    onStartMissedReview: () -> Unit,
    onStartDueFlashcards: () -> Unit,
    onOpenPlates: () -> Unit,
    onOpenOffline: () -> Unit,
    onOpenCategoryDrill: (IfrCategory) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenHoldingTrainer: () -> Unit,
    onOpenVorSim: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenWeatherLab: () -> Unit,
    onOpenOralPrep: () -> Unit,
    onOpenCheckrideChecklist: () -> Unit,
    onOpenClearanceLab: () -> Unit,
    onOpenEmergencyLab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize().background(cs.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Brand Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "IFR DECK",
                            style = MaterialTheme.typography.headlineLarge,
                            color = cs.onBackground,
                        )
                        Text(
                            text = "FAA Instrument Ground School",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ext.warningContainer)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Study streak",
                                tint = ext.warning,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.streakDays}d",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.onWarningContainer,
                            )
                        }
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("open_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search regulations, cards, plates, and notes",
                                tint = cs.onBackground,
                            )
                        }
                        IconButton(
                            onClick = onOpenOffline,
                            modifier = Modifier.testTag("open_offline_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = "Offline mode and settings",
                                tint = ext.success,
                            )
                        }
                    }
                }
            }

            // Hero Cockpit Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(24.dp)),
                ) {
                    LocalDrawableImage(
                        resId = R.drawable.img_hero_cockpit,
                        contentDescription = "Modern instrument flight deck flying above clouds",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ScrimDark, ScrimDark.copy(alpha = 0.65f), ScrimTransparent),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OfflineReadyBadge(
                                label = if (state.preferences.strictOfflineMode) "Offline Mode" else "Offline Ready",
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.hero_kicker),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = cs.primary,
                            )
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.displaySmall,
                                color = HeroTextPrimary,
                            )
                            Text(
                                text = "${state.questions.size} Q · ${state.flashcards.size} cards · ${ProcedurePlateBank.allPlates.size} plates",
                                style = MaterialTheme.typography.bodySmall,
                                color = HeroTextSecondary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onStartQuick10,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = cs.primary,
                                        contentColor = cs.onPrimary,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp).testTag("hero_quick_drill_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Quick 10", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Readiness Gauge Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(22.dp)),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ReadinessGauge(
                            percent = state.readinessPercent,
                            subtitle = if (state.readinessPercent >= 70) "ABOVE PASS" else "READINESS",
                            size = 136.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricInlineRow(
                                label = "Accuracy",
                                value = if (state.totalQuestionsAnswered == 0) "—" else "${state.overallAccuracyPercent}%",
                                valueColor = if (state.overallAccuracyPercent >= 70) ext.success else cs.onSurface,
                            )
                            MetricInlineRow(
                                label = "Answered",
                                value = "${state.totalQuestionsAnswered} Q",
                                valueColor = cs.onSurface,
                            )
                            MetricInlineRow(
                                label = "Cards Due",
                                value = "${state.dueCardsCount}",
                                valueColor = if (state.dueCardsCount > 0) ext.warning else ext.success,
                            )
                            MetricInlineRow(
                                label = "Mastered",
                                value = "${state.masteredCardsCount}/${state.flashcards.size}",
                                valueColor = cs.primary,
                            )
                        }
                    }
                }
            }

            // Quick Actions 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Flight Deck Actions",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionTile(
                            title = "Mock Exam",
                            subtitle = "${state.preferences.defaultExamLength} Q timed sim",
                            icon = Icons.Rounded.Timer,
                            accentColor = cs.primary,
                            onClick = onStartMockExam,
                            modifier = Modifier.weight(1f).testTag("action_mock_exam"),
                        )
                        QuickActionTile(
                            title = "Due Cards",
                            subtitle = "${state.dueCardsCount} ready now",
                            icon = Icons.Rounded.Style,
                            accentColor = cs.secondary,
                            onClick = onStartDueFlashcards,
                            modifier = Modifier.weight(1f).testTag("action_due_cards"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionTile(
                            title = "Review Missed",
                            subtitle = if (state.missedQuestionsCount == 0) "No missed yet" else "${state.missedQuestionsCount} to fix",
                            icon = Icons.Rounded.Replay,
                            accentColor = if (state.missedQuestionsCount > 0) ext.danger else ext.success,
                            onClick = onStartMissedReview,
                            modifier = Modifier.weight(1f).testTag("action_review_missed"),
                        )
                        QuickActionTile(
                            title = "Plates",
                            subtitle = "${state.platesPassedCount}/${ProcedurePlateBank.allPlates.size} passed",
                            icon = Icons.Rounded.Map,
                            accentColor = ext.success,
                            onClick = onOpenPlates,
                            modifier = Modifier.weight(1f).testTag("action_open_plates"),
                        )
                    }
                }
            }

            // Flight Deck Lab — Interactive Trainers & Checkride Prep
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Flight Deck Lab",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionTile(
                            title = "Hold Entries",
                            subtitle = "AIM 5-3-8 trainer",
                            icon = Icons.Rounded.RotateRight,
                            accentColor = cs.primary,
                            onClick = onOpenHoldingTrainer,
                            modifier = Modifier.weight(1f).testTag("lab_holding_trainer"),
                        )
                        QuickActionTile(
                            title = "VOR / BC Sim",
                            subtitle = "Live CDI needle",
                            icon = Icons.Rounded.Explore,
                            accentColor = cs.secondary,
                            onClick = onOpenVorSim,
                            modifier = Modifier.weight(1f).testTag("lab_vor_sim"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionTile(
                            title = "Weather Lab",
                            subtitle = "METAR/TAF 1-2-3",
                            icon = Icons.Rounded.Cloud,
                            accentColor = ext.warning,
                            onClick = onOpenWeatherLab,
                            modifier = Modifier.weight(1f).testTag("lab_weather"),
                        )
                        QuickActionTile(
                            title = "E6B & Math",
                            subtitle = "3° GS · Timer · Cold",
                            icon = Icons.Rounded.Calculate,
                            accentColor = ext.success,
                            onClick = onOpenCalculator,
                            modifier = Modifier.weight(1f).testTag("lab_calc"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionTile(
                            title = "CRAFT Copy",
                            subtitle = "ATC readback lab",
                            icon = Icons.Rounded.Radio,
                            accentColor = cs.primary,
                            onClick = onOpenClearanceLab,
                            modifier = Modifier.weight(1f).testTag("lab_clearance"),
                        )
                        QuickActionTile(
                            title = "IMC Failures",
                            subtitle = "91.185 & partial panel",
                            icon = Icons.Rounded.WarningAmber,
                            accentColor = ext.danger,
                            onClick = onOpenEmergencyLab,
                            modifier = Modifier.weight(1f).testTag("lab_emergency"),
                        )
                    }
                    QuickActionTile(
                        title = "DPE Checkride Oral Prep",
                        subtitle = "6 multi-part scenarios with examiner traps & citations",
                        icon = Icons.Rounded.RecordVoiceOver,
                        accentColor = cs.primary,
                        onClick = onOpenOralPrep,
                        modifier = Modifier.fillMaxWidth().testTag("lab_oral_prep"),
                    )
                    QuickActionTile(
                        title = "Checkride ACS & Cheat-Sheet",
                        subtitle = "${state.preferences.checkedAcsIds.size}/${CheckrideChecklistBank.items.size} tasks checked · key memory aids",
                        icon = Icons.Rounded.Checklist,
                        accentColor = ext.success,
                        onClick = onOpenCheckrideChecklist,
                        modifier = Modifier.fillMaxWidth().testTag("lab_checkride_checklist"),
                    )
                }
            }

            // Topics Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Ground School Topics",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "6 PACKS LOCAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.success,
                    )
                }
            }

            // Category Cards
            items(state.categoryStats, key = { it.category.id }) { stats ->
                TopicMasteryCard(
                    stats = stats,
                    onClick = { onOpenCategoryDrill(stats.category) },
                    modifier = Modifier.testTag("topic_card_${stats.category.id}"),
                )
            }
        }
    }
}

@Composable
private fun MetricInlineRow(
    label: String,
    value: String,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MonoMetricMedium,
            color = valueColor,
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainer,
        modifier = modifier
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun TopicMasteryCard(
    stats: CategoryStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val accent = categoryAccentColor(stats.category)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.14f)),
                ) {
                    Icon(
                        imageVector = categoryIcon(stats.category),
                        contentDescription = stats.category.title,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stats.category.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ext.success),
                        )
                    }
                    Text(
                        text = "${stats.category.refTag} · ${stats.totalQuestions} Q · ${stats.dueCards} cards due",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open ${stats.category.title}",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LinearProgressIndicator(
                    progress = { stats.coverageFraction },
                    color = accent,
                    trackColor = cs.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.weight(1f).height(6.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (stats.seenCount == 0) "0/${stats.totalQuestions}" else "${stats.accuracyPercent}% acc",
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        stats.seenCount == 0 -> cs.onSurfaceVariant
                        stats.accuracyPercent >= 70 -> ext.success
                        else -> ext.warning
                    },
                )
            }
        }
    }
}
