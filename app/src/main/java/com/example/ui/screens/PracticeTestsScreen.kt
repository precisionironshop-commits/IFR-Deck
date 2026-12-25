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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuizSessionEntity
import com.example.data.seed.IfrCategory
import com.example.ui.AppDashboardState
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoMetricMedium
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PracticeTestsScreen(
    state: AppDashboardState,
    onStartExamSim: (questionCount: Int, timed: Boolean, immediate: Boolean) -> Unit,
    onStartCategoryDrill: (IfrCategory) -> Unit,
    onStartMissedReview: () -> Unit,
    onStartBookmarkedReview: () -> Unit,
    onOpenSession: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var selectedLength by rememberSaveable { mutableIntStateOf(state.preferences.defaultExamLength) }
    var timedMode by rememberSaveable { mutableStateOf(state.preferences.timedExamDefault) }
    var instantFeedback by rememberSaveable { mutableStateOf(false) }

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
                        text = "Practice Tests",
                        style = MaterialTheme.typography.headlineLarge,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "FAA-style simulated exams & targeted topic drills",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            // Exam Simulator Builder Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.primary.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cs.primaryContainer),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "Exam simulator",
                                    tint = cs.primary,
                                )
                            }
                            Column {
                                Text(
                                    text = "IRA Written Exam Simulator",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = cs.onSurface,
                                )
                                Text(
                                    text = "70% passing score · Full rationale on review",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }

                        // Length Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "QUESTION COUNT",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val maxCount = state.questions.size.coerceAtLeast(10)
                                val options = listOf(10, 20, 40, 60, maxCount).filter { it <= maxCount }.distinct().sorted()
                                options.forEach { count ->
                                    val label = if (count == maxCount) "All ($count)" else "$count Q"
                                    FilterChip(
                                        selected = selectedLength == count,
                                        onClick = { selectedLength = count },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("exam_length_$count"),
                                    )
                                }
                            }
                        }

                        // Toggles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Countdown Timer", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    text = "${selectedLength * 90 / 60} min allowance (90s / Q)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = timedMode,
                                onCheckedChange = { timedMode = it },
                                modifier = Modifier.testTag("exam_timer_switch"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Instant Explanations", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    text = "Show answer & FAA ref after each tap",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = instantFeedback,
                                onCheckedChange = { instantFeedback = it },
                                modifier = Modifier.testTag("exam_instant_switch"),
                            )
                        }

                        Button(
                            onClick = { onStartExamSim(selectedLength, timedMode, instantFeedback) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_mock_exam_button"),
                        ) {
                            Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Start Exam ($selectedLength Questions)",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Targeted Review Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = cs.surfaceContainer,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = state.missedQuestionsCount > 0, onClick = onStartMissedReview)
                            .testTag("drill_missed_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Missed questions",
                                tint = if (state.missedQuestionsCount > 0) ext.danger else cs.onSurfaceVariant,
                            )
                            Column {
                                Text("Missed", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    text = "${state.missedQuestionsCount} questions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = cs.surfaceContainer,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = state.bookmarkedQuestionsCount > 0, onClick = onStartBookmarkedReview)
                            .testTag("drill_bookmarked_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = "Bookmarked questions",
                                tint = if (state.bookmarkedQuestionsCount > 0) ext.warning else cs.onSurfaceVariant,
                            )
                            Column {
                                Text("Saved", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    text = "${state.bookmarkedQuestionsCount} flagged",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Category Drills
            item {
                Text(
                    text = "Topic Drills",
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onBackground,
                )
            }

            items(state.categoryStats, key = { "drill_${it.category.id}" }) { stats ->
                val accent = categoryAccentColor(stats.category)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onStartCategoryDrill(stats.category) }
                        .testTag("start_drill_${stats.category.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.14f)),
                        ) {
                            Icon(
                                imageVector = categoryIcon(stats.category),
                                contentDescription = stats.category.title,
                                tint = accent,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stats.category.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                            Text(
                                text = "${stats.totalQuestions} Q · ${if (stats.seenCount == 0) "Not started" else "${stats.accuracyPercent}% accuracy"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        StatusPill(
                            text = "DRILL",
                            backgroundColor = accent.copy(alpha = 0.16f),
                            contentColor = accent,
                        )
                    }
                }
            }

            // Recent History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Recent Sessions",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                    )
                }
            }

            if (state.sessions.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "No completed tests yet. Start a topic drill or mock exam above — everything saves offline automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(state.sessions.take(15), key = { it.id }) { session ->
                    SessionHistoryRow(
                        session = session,
                        onClick = { onOpenSession(session.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionHistoryRow(
    session: QuizSessionEntity,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val pct = if (session.totalQuestions > 0) {
        ((session.correctCount.toFloat() / session.totalQuestions) * 100f).roundToInt()
    } else 0
    val passed = pct >= 70
    val dateLabel = SimpleDateFormat("MMM d · h:mm a", Locale.US).format(Date(session.completedAt))
    val mins = session.durationSeconds / 60
    val secs = session.durationSeconds % 60
    val timeLabel = String.format(Locale.US, "%d:%02d", mins, secs)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("session_row_${session.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                )
                Text(
                    text = "$dateLabel · ${session.correctCount}/${session.totalQuestions} · $timeLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "$pct%",
                    style = MonoMetricMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (passed) ext.success else ext.danger,
                )
                StatusPill(
                    text = if (passed) "PASS" else "REVIEW",
                    backgroundColor = if (passed) ext.successContainer else ext.dangerContainer,
                    contentColor = if (passed) ext.onSuccessContainer else ext.onDangerContainer,
                )
            }
        }
    }
}
