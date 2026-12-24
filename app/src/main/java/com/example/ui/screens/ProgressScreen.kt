package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.AcsStatRow
import com.example.ui.AppDashboardState
import com.example.ui.CategoryStats
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.ScoreTrendChart
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryIcon
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricMedium

@Composable
fun ProgressScreen(
    state: AppDashboardState,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    val studyMinutes = (state.totalStudySeconds / 60).coerceAtLeast(if (state.totalStudySeconds > 0) 1 else 0)
    val maxDayActions = (state.last7Days.maxOfOrNull { it.totalActions } ?: 1).coerceAtLeast(1)

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize().background(cs.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.headlineLarge,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "Written exam readiness & study consistency",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            // Readiness Overview Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(22.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ReadinessGauge(
                            percent = state.readinessPercent,
                            subtitle = if (state.readinessPercent >= 70) "PASS READY" else "BUILDING",
                            size = 156.dp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when {
                                state.readinessPercent >= 80 -> "Strong margin above the 70% FAA passing line."
                                state.readinessPercent >= 70 -> "Above passing — keep drilling weak domains for buffer."
                                state.totalQuestionsAnswered == 0 -> "Answer questions and flip cards to calibrate readiness."
                                else -> "Target 70%+ across all 6 topics before booking your written."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            // Key Metrics 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatCard(
                            label = "Best Score",
                            value = state.bestMockScorePercent?.let { "$it%" } ?: "—",
                            icon = Icons.Rounded.Verified,
                            accent = ext.success,
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            label = "Streak",
                            value = "${state.streakDays} days",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accent = ext.warning,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatCard(
                            label = "Study Time",
                            value = if (studyMinutes >= 60) "${studyMinutes / 60}h ${studyMinutes % 60}m" else "${studyMinutes}m",
                            icon = Icons.Rounded.Schedule,
                            accent = cs.primary,
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            label = "Cards Mastered",
                            value = "${state.masteredCardsCount}/${state.flashcards.size}",
                            icon = Icons.Rounded.TrendingUp,
                            accent = cs.secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Score Trend Chart
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(22.dp)),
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
                            Text("Exam Score Trend", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                            Text(
                                text = "${state.sessions.size} sessions",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        ScoreTrendChart(scores = state.recentSessionScores)
                    }
                }
            }

            // 7-Day Activity Strip
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(22.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Last 7 Days", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                            Text(
                                text = "Today: ${state.todayQuestionsAnswered + state.todayCardsReviewed}",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().height(92.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            state.last7Days.forEach { day ->
                                val ratio = (day.totalActions.toFloat() / maxDayActions).coerceIn(0f, 1f)
                                val barHeight = (10 + (54 * ratio)).dp
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when {
                                                    day.totalActions == 0 -> cs.surfaceContainerHighest
                                                    day.isToday -> cs.primary
                                                    else -> ext.success.copy(alpha = 0.8f)
                                                },
                                            ),
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = day.label.take(1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day.isToday) cs.primary else cs.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Mastery Bars
            item {
                Text(
                    text = "Mastery by Domain",
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onBackground,
                )
            }

            items(state.categoryStats, key = { "prog_${it.category.id}" }) { stats ->
                MasteryBarRow(stats = stats)
            }

            // FAA-S-ACS-8C Weak Areas Breakdown
            if (state.acsStats.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "ACS Task Breakdown",
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onBackground,
                        )
                        Text(
                            text = "FAA-S-ACS-8C areas sorted weakest first",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                        modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val topRows = state.acsStats.take(8)
                            topRows.forEach { row ->
                                AcsTaskRow(row = row)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AcsTaskRow(row: AcsStatRow) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val color = when {
        row.seenCount == 0 -> cs.onSurfaceVariant
        row.accuracyPercent >= 80 -> ext.success
        row.accuracyPercent >= 65 -> ext.warning
        else -> ext.danger
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StatusPill(
            text = row.prefix,
            backgroundColor = cs.surfaceContainerHigh,
            contentColor = cs.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurface,
                maxLines = 1,
            )
            Text(
                text = "${row.totalQuestions} Q · ${if (row.seenCount == 0) "Not tried" else "${row.correctCount}/${row.seenCount} hits"}",
                style = MonoCodeStyle,
                color = cs.onSurfaceVariant,
            )
        }
        Text(
            text = if (row.seenCount == 0) "—" else "${row.accuracyPercent}%",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainer,
        modifier = modifier.border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = value,
                style = MonoMetricMedium.copy(fontWeight = FontWeight.Bold),
                color = cs.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MasteryBarRow(stats: CategoryStats) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val barColor = when {
        stats.seenCount == 0 -> cs.surfaceContainerHighest
        stats.accuracyPercent >= 80 -> ext.success
        stats.accuracyPercent >= 65 -> ext.warning
        else -> ext.danger
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = categoryIcon(stats.category),
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stats.category.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                    )
                }
                Text(
                    text = if (stats.seenCount == 0) "No data" else "${stats.accuracyPercent}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (stats.seenCount == 0) cs.onSurfaceVariant else barColor,
                )
            }
            LinearProgressIndicator(
                progress = { if (stats.seenCount == 0) 0f else stats.accuracyPercent / 100f },
                color = barColor,
                trackColor = cs.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                modifier = Modifier.fillMaxWidth().height(7.dp),
            )
            Text(
                text = "${stats.answeredQuestions}/${stats.totalQuestions} questions tried · ${stats.masteredCards}/${stats.totalCards} cards mastered",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
    }
}
