package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.data.seed.IfrCategory
import com.example.ui.ActiveQuizState
import com.example.ui.components.AviationDiagramCard
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSessionScreen(
    quiz: ActiveQuizState,
    onSelectAnswer: (questionId: String, optionIndex: Int) -> Unit,
    onToggleFlag: (questionId: String) -> Unit,
    onToggleBookmark: (questionId: String) -> Unit,
    onSaveNote: (questionId: String, note: String) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val question = quiz.currentQuestion ?: return

    var showExitDialog by remember { mutableStateOf(false) }
    var showNavigatorSheet by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    if (showNoteDialog) {
        NoteEditorDialog(
            title = "Note · ${question.acsCode.ifBlank { question.faaReference }}",
            initialNote = question.userNote,
            onSave = { onSaveNote(question.id, it) },
            onDismiss = { showNoteDialog = false },
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Leave this session?") },
            text = { Text("You have answered ${quiz.answeredCount} of ${quiz.questions.size} questions.") },
            confirmButton = {
                TextButton(onClick = { showExitDialog = false; onExit() }) {
                    Text("Exit", color = ext.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Keep Studying") }
            },
        )
    }

    if (showSubmitConfirm) {
        val unanswered = quiz.questions.size - quiz.answeredCount
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit Exam?") },
            text = {
                Text(
                    if (unanswered > 0) "You still have $unanswered unanswered question(s). Submit and grade now?"
                    else "All ${quiz.questions.size} questions answered. Ready to view your score?",
                )
            },
            confirmButton = {
                TextButton(onClick = { showSubmitConfirm = false; onFinish() }) {
                    Text("Submit", color = cs.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) { Text("Review") }
            },
        )
    }

    if (showNavigatorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNavigatorSheet = false },
            containerColor = cs.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Question Navigator",
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onSurface,
                )
                Text(
                    text = "${quiz.answeredCount}/${quiz.questions.size} answered · ${quiz.flaggedIds.size} flagged",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.height(260.dp),
                ) {
                    itemsIndexed(quiz.questions) { idx, q ->
                        val answered = quiz.answers.containsKey(q.id)
                        val flagged = q.id in quiz.flaggedIds
                        val isCurrent = idx == quiz.currentIndex
                        val bg = when {
                            isCurrent -> cs.primary
                            answered -> cs.primaryContainer
                            else -> cs.surfaceContainerHighest
                        }
                        val fg = when {
                            isCurrent -> cs.onPrimary
                            answered -> cs.onPrimaryContainer
                            else -> cs.onSurfaceVariant
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(
                                    width = if (flagged) 2.dp else 1.dp,
                                    color = if (flagged) ext.warning else cs.outlineVariant,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable {
                                    onGoToQuestion(idx)
                                    showNavigatorSheet = false
                                },
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                                color = fg,
                            )
                        }
                    }
                }
            }
        }
    }

    val selectedIndex = quiz.answers[question.id]
    val showFeedback = quiz.immediateFeedback && selectedIndex != null
    val isFlagged = question.id in quiz.flaggedIds
    val category = IfrCategory.fromId(question.category)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { showExitDialog = true },
                modifier = Modifier.testTag("quiz_close_button"),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Exit quiz", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quiz.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = "Question ${quiz.currentIndex + 1} of ${quiz.questions.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
            if (quiz.isTimed) {
                val rem = quiz.remainingSeconds
                val timerText = String.format(Locale.US, "%d:%02d", rem / 60, rem % 60)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (rem < 120) ext.dangerContainer else cs.surfaceContainerHigh)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Time remaining",
                        tint = if (rem < 120) ext.danger else cs.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timerText,
                        style = MonoCodeStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = if (rem < 120) ext.onDangerContainer else cs.onSurface,
                    )
                }
            }
            IconButton(
                onClick = { showNavigatorSheet = true },
                modifier = Modifier.testTag("quiz_navigator_button"),
            ) {
                Icon(Icons.Rounded.GridView, contentDescription = "Question navigator", tint = cs.onBackground)
            }
        }

        // Progress Indicator
        LinearProgressIndicator(
            progress = { (quiz.currentIndex + 1).toFloat() / quiz.questions.size.coerceAtLeast(1) },
            color = cs.primary,
            trackColor = cs.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(5.dp),
        )

        // Scrollable Question Body (single-column portrait, 2-column side-by-side landscape)
        BoxWithConstraints(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            val wideQuiz = maxWidth > maxHeight && maxWidth >= 600.dp

            val metaHeaderContent: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        StatusPill(
                            text = if (question.acsCode.isNotBlank()) question.acsCode else category.code,
                            backgroundColor = cs.primaryContainer,
                            contentColor = cs.onPrimaryContainer,
                        )
                        StatusPill(
                            text = question.faaReference,
                            backgroundColor = cs.surfaceContainerHigh,
                            contentColor = cs.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showNoteDialog = true },
                            modifier = Modifier.testTag("quiz_note_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = "Personal study note",
                                tint = if (question.userNote.isNotBlank()) ext.warning else cs.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onToggleFlag(question.id) },
                            modifier = Modifier.testTag("quiz_flag_button"),
                        ) {
                            Icon(
                                imageVector = if (isFlagged) Icons.Rounded.Flag else Icons.Outlined.Flag,
                                contentDescription = if (isFlagged) "Unflag question" else "Flag question for review",
                                tint = if (isFlagged) ext.warning else cs.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(question.id) },
                            modifier = Modifier.testTag("quiz_bookmark_button"),
                        ) {
                            Icon(
                                imageVector = if (question.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (question.isBookmarked) "Remove bookmark" else "Bookmark question",
                                tint = if (question.isBookmarked) cs.primary else cs.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            val optionsContent: @Composable () -> Unit = {
                val optionLabels = listOf("A", "B", "C", "D")
                val allOptions = question.options()
                val displayOrder = quiz.optionOrders[question.id] ?: allOptions.indices.toList()
                displayOrder.forEachIndexed { displayIdx, canonicalIdx ->
                    val optionText = allOptions.getOrNull(canonicalIdx) ?: return@forEachIndexed
                    val isSelected = selectedIndex == canonicalIdx
                    val isCorrect = canonicalIdx == question.correctIndex

                    val containerColor = when {
                        showFeedback && isCorrect -> ext.successContainer
                        showFeedback && isSelected && !isCorrect -> ext.dangerContainer
                        isSelected -> cs.primaryContainer
                        else -> cs.surfaceContainer
                    }
                    val borderColor = when {
                        showFeedback && isCorrect -> ext.success
                        showFeedback && isSelected && !isCorrect -> ext.danger
                        isSelected -> cs.primary
                        else -> cs.outlineVariant
                    }
                    val badgeColor = when {
                        showFeedback && isCorrect -> ext.success
                        showFeedback && isSelected && !isCorrect -> ext.danger
                        isSelected -> cs.primary
                        else -> cs.surfaceContainerHighest
                    }
                    val badgeTextColor = when {
                        showFeedback && (isCorrect || isSelected) -> cs.onPrimary
                        isSelected -> cs.onPrimary
                        else -> cs.onSurfaceVariant
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = containerColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(width = if (isSelected || (showFeedback && isCorrect)) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !showFeedback) { onSelectAnswer(question.id, canonicalIdx) }
                            .testTag("quiz_option_$displayIdx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(badgeColor),
                            ) {
                                Text(
                                    text = optionLabels.getOrElse(displayIdx) { "?" },
                                    style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                                    color = badgeTextColor,
                                )
                            }
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = cs.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (showFeedback && isCorrect) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = ext.success)
                            } else if (showFeedback && isSelected && !isCorrect) {
                                Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = ext.danger)
                            }
                        }
                    }
                }
            }

            val explanationContent: @Composable () -> Unit = {
                androidx.compose.animation.AnimatedVisibility(visible = showFeedback) {
                    val gotItRight = selectedIndex == question.correctIndex
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (gotItRight) ext.successContainer.copy(alpha = 0.5f) else cs.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (gotItRight) ext.success.copy(alpha = 0.45f) else cs.outlineVariant,
                                RoundedCornerShape(18.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (gotItRight) "CORRECT · ${question.faaReference}" else "EXPLANATION · ${question.faaReference}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (gotItRight) ext.success else cs.primary,
                            )
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurface,
                            )
                            if (question.userNote.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ext.warningContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "MY NOTE: ${question.userNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.onWarningContainer,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (wideQuiz) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        metaHeaderContent()
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onBackground,
                        )
                        if (question.diagramType.isNotBlank()) {
                            AviationDiagramCard(diagramType = question.diagramType)
                        }
                        explanationContent()
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        optionsContent()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    metaHeaderContent()
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onBackground,
                    )
                    if (question.diagramType.isNotBlank()) {
                        AviationDiagramCard(diagramType = question.diagramType)
                    }
                    optionsContent()
                    explanationContent()
                }
            }
        }

        // Bottom Navigation Bar
        Surface(
            color = cs.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().border(width = 1.dp, color = cs.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = quiz.currentIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("quiz_prev_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prev")
                }

                val isLast = quiz.currentIndex == quiz.questions.lastIndex
                if (isLast) {
                    Button(
                        onClick = { showSubmitConfirm = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.success,
                            contentColor = cs.onPrimary,
                        ),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("quiz_submit_button"),
                    ) {
                        Text("Finish & Score", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("quiz_next_button"),
                    ) {
                        Text("Next Question", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
