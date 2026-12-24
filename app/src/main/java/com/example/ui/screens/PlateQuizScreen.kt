package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.ActivePlateQuizState
import com.example.ui.components.InteractiveProcedurePlateView
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlateQuizScreen(
    quiz: ActivePlateQuizState,
    onSelectAnswer: (questionId: String, optionIndex: Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onBackToPlate: () -> Unit,
    onExitToHub: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var showPlateSheet by remember { mutableStateOf(false) }
    var sheetScale by remember { mutableFloatStateOf(1f) }
    var sheetOffX by remember { mutableFloatStateOf(0f) }
    var sheetOffY by remember { mutableFloatStateOf(0f) }

    BackHandler { onBackToPlate() }

    if (showPlateSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlateSheet = false },
            containerColor = cs.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 18.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${quiz.plate.title} — Reference",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                    )
                    Text(
                        text = "Pinch to zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                InteractiveProcedurePlateView(
                    plate = quiz.plate,
                    nightMode = false,
                    scale = sheetScale,
                    offsetX = sheetOffX,
                    offsetY = sheetOffY,
                    selectedHotspotId = null,
                    showHotspots = false,
                    onTransform = { zoom, panX, panY ->
                        val next = (sheetScale * zoom).coerceIn(1f, 2.6f)
                        sheetScale = next
                        if (next > 1.01f) {
                            val maxPan = (next - 1f) * 320f
                            sheetOffX = (sheetOffX + panX).coerceIn(-maxPan, maxPan)
                            sheetOffY = (sheetOffY + panY).coerceIn(-maxPan * 1.3f, maxPan * 1.3f)
                        } else {
                            sheetOffX = 0f
                            sheetOffY = 0f
                        }
                    },
                    onSelectHotspot = {},
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBackToPlate, modifier = Modifier.testTag("plate_quiz_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Back to plate", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${quiz.plate.title} Quiz",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = if (quiz.isComplete) "Debrief" else "Question ${quiz.currentIndex + 1} of ${quiz.plate.questions.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
            if (!quiz.isComplete) {
                if (quiz.blindMode) {
                    StatusPill(
                        text = "BLIND CHECK",
                        backgroundColor = ext.warningContainer,
                        contentColor = ext.onWarningContainer,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                } else {
                    OutlinedButton(
                        onClick = { showPlateSheet = true },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.height(48.dp).padding(end = 6.dp).testTag("peek_plate_button"),
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Plate", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        LinearProgressIndicator(
            progress = {
                if (quiz.isComplete) 1f
                else (quiz.currentIndex + 1).toFloat() / quiz.plate.questions.size.coerceAtLeast(1)
            },
            color = cs.primary,
            trackColor = cs.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(5.dp),
        )

        if (quiz.isComplete) {
            val passed = quiz.finalScorePercent >= 80
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(20.dp),
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        StatusPill(
                            text = if (passed) "CHECK PASSED" else "REVIEW PLATE",
                            backgroundColor = if (passed) ext.successContainer else ext.warningContainer,
                            contentColor = if (passed) ext.onSuccessContainer else ext.onWarningContainer,
                        )
                        ReadinessGauge(
                            percent = quiz.finalScorePercent,
                            subtitle = "${quiz.finalCorrectCount}/${quiz.plate.questions.size} RIGHT",
                            size = 148.dp,
                        )
                        Text(
                            text = if (passed) "Solid plate brief! You pulled every critical altitude, course, and missed-approach detail cleanly."
                            else "Re-open the plate and tap the numbered callouts to lock in the minimums and symbology.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onBackToPlate,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("Study Plate")
                            }
                            Button(
                                onClick = onExitToHub,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("plate_quiz_done_button"),
                            ) {
                                Text("All Plates")
                            }
                        }
                    }
                }
            }
        } else {
            val question = quiz.currentQuestion ?: return
            val selected = quiz.answers[question.id]
            val answered = selected != null

            Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    StatusPill(
                        text = question.referenceTag.uppercase(),
                        backgroundColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    )

                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onBackground,
                    )

                    val letters = listOf("A", "B", "C", "D")
                    question.options.forEachIndexed { idx, opt ->
                        val isSelected = selected == idx
                        val isCorrect = idx == question.correctIndex
                        val bg = when {
                            answered && isCorrect -> ext.successContainer
                            answered && isSelected && !isCorrect -> ext.dangerContainer
                            else -> cs.surfaceContainer
                        }
                        val borderCol = when {
                            answered && isCorrect -> ext.success
                            answered && isSelected && !isCorrect -> ext.danger
                            else -> cs.outlineVariant
                        }
                        val badgeCol = when {
                            answered && isCorrect -> ext.success
                            answered && isSelected && !isCorrect -> ext.danger
                            else -> cs.surfaceContainerHighest
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(if (answered && (isCorrect || isSelected)) 1.5.dp else 1.dp, borderCol, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !answered) { onSelectAnswer(question.id, idx) }
                                .testTag("plate_quiz_option_$idx"),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(30.dp).clip(CircleShape).background(badgeCol),
                                ) {
                                    Text(
                                        text = letters[idx],
                                        style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                                        color = if (answered && (isCorrect || isSelected)) cs.onPrimary else cs.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = cs.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (answered && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = ext.success)
                                } else if (answered && isSelected && !isCorrect) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = ext.danger)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = answered) {
                        val right = selected == question.correctIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (right) ext.successContainer.copy(alpha = 0.5f) else cs.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (right) ext.success.copy(alpha = 0.4f) else cs.outlineVariant, RoundedCornerShape(16.dp)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (right) "CORRECT · ${question.referenceTag}" else "PLATE CHECK · ${question.referenceTag}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (right) ext.success else cs.primary,
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Nav
            Surface(
                color = cs.surface,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth().border(width = 1.dp, color = cs.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = quiz.currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev")
                    }

                    val isLast = quiz.currentIndex == quiz.plate.questions.lastIndex
                    Button(
                        onClick = if (isLast) onFinish else onNext,
                        enabled = answered,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLast) ext.success else cs.primary,
                            contentColor = cs.onPrimary,
                        ),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("plate_quiz_next_button"),
                    ) {
                        Text(if (isLast) "Finish Plate Quiz" else "Next Question", style = MaterialTheme.typography.labelLarge)
                        if (!isLast) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
