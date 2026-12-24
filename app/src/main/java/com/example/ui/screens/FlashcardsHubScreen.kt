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
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.seed.IfrCategory
import com.example.ui.AppDashboardState
import com.example.ui.CategoryStats
import com.example.ui.FlashcardFilter
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoMetricMedium

@Composable
fun FlashcardsHubScreen(
    state: AppDashboardState,
    selectedFilter: FlashcardFilter,
    onSelectFilter: (FlashcardFilter) -> Unit,
    onStartDeck: (IfrCategory?, FlashcardFilter) -> Unit,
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
            item {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "Flashcards",
                        style = MaterialTheme.typography.headlineLarge,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "SM-2 spaced repetition · Mnemonics & avionics schematics",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            // Summary Banner Card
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
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            DeckStatColumn("Due Now", "${state.dueCardsCount}", ext.warning)
                            DeckStatColumn("Learning", "${state.learningCardsCount}", cs.primary)
                            DeckStatColumn("Mastered", "${state.masteredCardsCount}", ext.success)
                            DeckStatColumn("Total", "${state.flashcards.size}", cs.onSurface)
                        }

                        Button(
                            onClick = { onStartDeck(null, selectedFilter) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.secondary,
                                contentColor = cs.onSecondary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("study_all_flashcards_button"),
                        ) {
                            Icon(imageVector = Icons.Rounded.Style, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Study All Decks (${selectedFilter.label})",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlashcardFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("card_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Topic Decks",
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onBackground,
                )
            }

            items(state.categoryStats, key = { "deck_${it.category.id}" }) { stats ->
                FlashcardDeckCard(
                    stats = stats,
                    onClick = { onStartDeck(stats.category, selectedFilter) },
                )
            }
        }
    }
}

@Composable
private fun DeckStatColumn(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MonoMetricMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FlashcardDeckCard(
    stats: CategoryStats,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val accent = categoryAccentColor(stats.category)
    val masteryFraction = if (stats.totalCards > 0) {
        stats.masteredCards.toFloat() / stats.totalCards
    } else 0f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("deck_card_${stats.category.id}"),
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
                    Text(
                        text = stats.category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                    )
                    Text(
                        text = "${stats.totalCards} cards · ${stats.masteredCards} mastered",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                if (stats.dueCards > 0) {
                    StatusPill(
                        text = "${stats.dueCards} DUE",
                        backgroundColor = ext.warningContainer,
                        contentColor = ext.onWarningContainer,
                    )
                } else {
                    StatusPill(
                        text = "CAUGHT UP",
                        backgroundColor = ext.successContainer,
                        contentColor = ext.onSuccessContainer,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open deck",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { masteryFraction },
                color = accent,
                trackColor = cs.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                modifier = Modifier.fillMaxWidth().height(6.dp),
            )
        }
    }
}
