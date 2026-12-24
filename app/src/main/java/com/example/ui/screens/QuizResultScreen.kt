package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.SessionDetail
import com.example.data.repository.SessionReviewItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.local.QuestionEntity
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.StatusPill
import com.example.ui.theme.HeroTextPrimary
import com.example.ui.theme.HeroTextSecondary
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.ScrimDark
import com.example.ui.theme.ScrimTransparent
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun QuizResultScreen(
    detail: SessionDetail,
    onDone: () -> Unit,
    onRetryMissed: () -> Unit,
    onSaveNote: (questionId: String, note: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var noteTarget by remember { mutableStateOf<QuestionEntity?>(null) }

    BackHandler { onDone() }

    noteTarget?.let { target ->
        NoteEditorDialog(
            title = "Note · ${target.acsCode.ifBlank { target.faaReference }}",
            initialNote = target.userNote,
            onSave = { onSaveNote(target.id, it) },
            onDismiss = { noteTarget = null },
        )
    }

    val session = detail.session
    val scorePct = if (session.totalQuestions > 0) {
        ((session.correctCount.toFloat() / session.totalQuestions) * 100f).roundToInt()
    } else 0
    val passed = scorePct >= 70
    val missedCount = (session.totalQuestions - session.correctCount).coerceAtLeast(0)
    val mins = session.durationSeconds / 60
    val secs = session.durationSeconds % 60
    val timeText = String.format(Locale.US, "%d:%02d", mins, secs)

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
            IconButton(onClick = onDone, modifier = Modifier.testTag("result_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Close results", tint = cs.onBackground)
            }
            Text(
                text = "Exam Debrief",
                style = MaterialTheme.typography.titleLarge,
                color = cs.onBackground,
                modifier = Modifier.weight(1f),
            )
            StatusPill(
                text = if (passed) "PASS · ≥70%" else "NEEDS REVIEW",
                backgroundColor = if (passed) ext.successContainer else ext.dangerContainer,
                contentColor = if (passed) ext.onSuccessContainer else ext.onDangerContainer,
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header Illustration Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, cs.outlineVariant, RoundedCornerShape(22.dp)),
                    ) {
                        LocalDrawableImage(
                            resId = R.drawable.img_breakout_clear,
                            contentDescription = "Aircraft breaking through clouds into clear sky",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.horizontalGradient(
                                    colors = listOf(ScrimDark, ScrimDark.copy(alpha = 0.55f), ScrimTransparent),
                                ),
                            ),
                        )
                        Column(
                            modifier = Modifier.fillMaxSize().padding(18.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = if (passed) "Clear on Top — Passed!" else "Stay on the Gauges",
                                style = MaterialTheme.typography.headlineMedium,
                                color = HeroTextPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${session.title} · ${session.correctCount}/${session.totalQuestions} correct in $timeText",
                                style = MaterialTheme.typography.bodySmall,
                                color = HeroTextSecondary,
                            )
                        }
                    }
                }

                // Score Ring Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                        modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(22.dp)),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ReadinessGauge(
                                percent = scorePct,
                                subtitle = if (passed) "FAA PASS" else "BELOW 70%",
                                size = 148.dp,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (missedCount > 0) {
                                    OutlinedButton(
                                        onClick = onRetryMissed,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("result_retry_missed_button"),
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry $missedCount Missed")
                                    }
                                }
                                Button(
                                    onClick = onDone,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("result_done_button"),
                                ) {
                                    Text("Done")
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Question-by-Question Review",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                itemsIndexed(detail.items, key = { idx, item -> "${item.question.id}_$idx" }) { idx, item ->
                    ReviewAnswerCard(
                        index = idx + 1,
                        item = item,
                        onEditNote = { noteTarget = item.question },
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewAnswerCard(
    index: Int,
    item: SessionReviewItem,
    onEditNote: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val options = item.question.options()
    val userText = options.getOrNull(item.selectedIndex) ?: "Skipped"
    val correctText = options.getOrNull(item.question.correctIndex) ?: ""

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (item.isCorrect) ext.success.copy(alpha = 0.4f) else ext.danger.copy(alpha = 0.45f),
                RoundedCornerShape(18.dp),
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (item.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                        contentDescription = if (item.isCorrect) "Correct" else "Incorrect",
                        tint = if (item.isCorrect) ext.success else ext.danger,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = buildString {
                            append("Q$index")
                            if (item.question.acsCode.isNotBlank()) append(" · ${item.question.acsCode}")
                            append(" · ${item.question.faaReference}")
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (item.isCorrect) ext.success else ext.danger,
                    )
                }
                IconButton(onClick = onEditNote) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "Add or edit personal note",
                        tint = if (item.question.userNote.isNotBlank()) ext.warning else cs.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = item.question.prompt,
                style = MaterialTheme.typography.titleSmall,
                color = cs.onSurface,
            )
            if (!item.isCorrect) {
                Text(
                    text = "Your answer: $userText",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.danger,
                )
            }
            Text(
                text = "Correct: $correctText",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = ext.success,
            )
            Text(
                text = item.question.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
            if (item.question.userNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.warningContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "MY NOTE: ${item.question.userNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.onWarningContainer,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
    }
}
