package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.FlashcardEntity
import com.example.data.repository.CardRating
import com.example.data.repository.Sm2Result
import com.example.data.seed.IfrCategory
import com.example.ui.ActiveDeckState
import com.example.ui.components.AviationDiagramCard
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricMedium

@Composable
fun FlashcardStudyScreen(
    deck: ActiveDeckState,
    previewInterval: (FlashcardEntity, CardRating) -> Sm2Result,
    onFlip: () -> Unit,
    onRate: (CardRating) -> Unit,
    onPrevious: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSaveNote: (cardId: String, note: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var showNoteDialog by remember { mutableStateOf(false) }

    BackHandler { onClose() }

    if (showNoteDialog) {
        deck.currentCard?.let { card ->
            NoteEditorDialog(
                title = "Card Note · ${card.codeBadge.ifBlank { IfrCategory.fromId(card.category).code }}",
                initialNote = card.userNote,
                onSave = { onSaveNote(card.id, it) },
                onDismiss = { showNoteDialog = false },
            )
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
            IconButton(onClick = onClose, modifier = Modifier.testTag("flashcard_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Close flashcards", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deck.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = if (deck.isComplete) "Session complete" else "Card ${deck.currentIndex + 1} of ${deck.cards.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
            if (!deck.isComplete && deck.currentIndex > 0) {
                IconButton(onClick = onPrevious, modifier = Modifier.testTag("flashcard_prev_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous card", tint = cs.onBackground)
                }
            }
            deck.currentCard?.let { card ->
                if (!deck.isComplete) {
                    IconButton(
                        onClick = { showNoteDialog = true },
                        modifier = Modifier.testTag("flashcard_note_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Personal card note",
                            tint = if (card.userNote.isNotBlank()) ext.warning else cs.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { onToggleBookmark(card.id) },
                        modifier = Modifier.testTag("flashcard_bookmark_button"),
                    ) {
                        Icon(
                            imageVector = if (card.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (card.isBookmarked) "Unbookmark card" else "Bookmark card",
                            tint = if (card.isBookmarked) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        LinearProgressIndicator(
            progress = {
                if (deck.cards.isEmpty()) 0f
                else if (deck.isComplete) 1f
                else (deck.currentIndex + 1).toFloat() / deck.cards.size
            },
            color = cs.secondary,
            trackColor = cs.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(5.dp),
        )

        if (deck.isComplete) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(24.dp),
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).border(1.dp, cs.outlineVariant, RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        LocalDrawableImage(
                            resId = R.drawable.img_breakout_clear,
                            contentDescription = "Completed flashcard session",
                            modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)),
                        )
                        Text("Deck Complete!", style = MaterialTheme.typography.headlineMedium, color = cs.onSurface)
                        Text(
                            text = "You reviewed ${deck.reviewedCount} card(s). ${deck.ratedGoodOrEasyCount} rated Good/Easy and scheduled further out with SM-2.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onClose,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("flashcard_done_button"),
                        ) {
                            Text("Back to Decks")
                        }
                    }
                }
            }
        } else {
            val card = deck.currentCard ?: return
            val category = IfrCategory.fromId(card.category)

            val rotationY by animateFloatAsState(
                targetValue = if (deck.isFlipped) 180f else 0f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "card_flip",
            )
            val showBackFace = rotationY >= 90f

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .graphicsLayer {
                            this.rotationY = rotationY
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (showBackFace) cs.surfaceContainerHigh else cs.surfaceContainer)
                        .border(
                            width = 1.5.dp,
                            color = if (showBackFace) cs.secondary.copy(alpha = 0.55f) else cs.outlineVariant,
                            shape = RoundedCornerShape(26.dp),
                        )
                        .clickable(onClick = onFlip)
                        .testTag("flashcard_surface"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                            .graphicsLayer {
                                if (showBackFace) this.rotationY = 180f
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = category.code,
                                backgroundColor = cs.secondaryContainer,
                                contentColor = cs.onSecondaryContainer,
                            )
                            if (card.codeBadge.isNotBlank()) {
                                StatusPill(
                                    text = card.codeBadge,
                                    backgroundColor = cs.primaryContainer,
                                    contentColor = cs.onPrimaryContainer,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (showBackFace) "ANSWER" else "PROMPT",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (showBackFace) cs.secondary else cs.primary,
                        )

                        Text(
                            text = if (showBackFace) card.back else card.front,
                            style = if (showBackFace) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                            color = cs.onSurface,
                            textAlign = TextAlign.Center,
                        )

                        if (showBackFace && card.diagramType.isNotBlank()) {
                            AviationDiagramCard(diagramType = card.diagramType)
                        }

                        if (showBackFace && card.memoryHook.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cs.surfaceContainerLowest,
                                modifier = Modifier.fillMaxWidth().border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp)),
                            ) {
                                Text(
                                    text = card.memoryHook,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        if (showBackFace && card.userNote.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.warningContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "MY NOTE: ${card.userNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.onWarningContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (showBackFace) Icons.Rounded.Flip else Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (showBackFace) "Rate recall below or tap to flip" else "Tap card to reveal answer",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Bottom SM-2 Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                AnimatedVisibility(visible = deck.isFlipped) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RatingButton(
                            rating = CardRating.AGAIN,
                            intervalLabel = previewInterval(card, CardRating.AGAIN).displayLabel,
                            container = ext.dangerContainer,
                            content = ext.onDangerContainer,
                            onClick = { onRate(CardRating.AGAIN) },
                            modifier = Modifier.weight(1f).testTag("rate_again"),
                        )
                        RatingButton(
                            rating = CardRating.HARD,
                            intervalLabel = previewInterval(card, CardRating.HARD).displayLabel,
                            container = ext.warningContainer,
                            content = ext.onWarningContainer,
                            onClick = { onRate(CardRating.HARD) },
                            modifier = Modifier.weight(1f).testTag("rate_hard"),
                        )
                        RatingButton(
                            rating = CardRating.GOOD,
                            intervalLabel = previewInterval(card, CardRating.GOOD).displayLabel,
                            container = cs.primaryContainer,
                            content = cs.onPrimaryContainer,
                            onClick = { onRate(CardRating.GOOD) },
                            modifier = Modifier.weight(1f).testTag("rate_good"),
                        )
                        RatingButton(
                            rating = CardRating.EASY,
                            intervalLabel = previewInterval(card, CardRating.EASY).displayLabel,
                            container = ext.successContainer,
                            content = ext.onSuccessContainer,
                            onClick = { onRate(CardRating.EASY) },
                            modifier = Modifier.weight(1f).testTag("rate_easy"),
                        )
                    }
                }
                if (!deck.isFlipped) {
                    Button(
                        onClick = onFlip,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cs.primary,
                            contentColor = cs.onPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("flashcard_reveal_button"),
                    ) {
                        Text("Show Answer", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingButton(
    rating: CardRating,
    intervalLabel: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = container,
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = rating.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = content,
            )
            Text(
                text = intervalLabel,
                style = MonoCodeStyle,
                color = content.copy(alpha = 0.85f),
            )
        }
    }
}
