package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.FlashcardEntity
import com.example.data.local.QuestionEntity
import com.example.data.seed.OralPrepBank
import com.example.data.seed.ProcedurePlate
import com.example.data.seed.ProcedurePlateBank
import com.example.ui.AppDashboardState
import com.example.ui.components.StatusPill
import com.example.ui.theme.IfrTheme

@Composable
fun SearchScreen(
    state: AppDashboardState,
    onOpenPlate: (ProcedurePlate) -> Unit,
    onOpenOralPrep: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    BackHandler { onBack() }

    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val qTrim = query.trim().lowercase()

    val matchedPlates = remember(qTrim) {
        if (qTrim.isEmpty()) ProcedurePlateBank.allPlates.take(3)
        else ProcedurePlateBank.allPlates.filter {
            it.title.lowercase().contains(qTrim) ||
                it.airportCode.lowercase().contains(qTrim) ||
                it.summary.lowercase().contains(qTrim) ||
                it.minimumsLine.lowercase().contains(qTrim)
        }
    }

    val matchedQuestions: List<QuestionEntity> = remember(qTrim, state.questions) {
        if (qTrim.length < 2) emptyList()
        else state.questions.filter {
            it.prompt.lowercase().contains(qTrim) ||
                it.explanation.lowercase().contains(qTrim) ||
                it.faaReference.lowercase().contains(qTrim) ||
                it.acsCode.lowercase().contains(qTrim) ||
                it.userNote.lowercase().contains(qTrim)
        }.take(20)
    }

    val matchedCards: List<FlashcardEntity> = remember(qTrim, state.flashcards) {
        if (qTrim.length < 2) emptyList()
        else state.flashcards.filter {
            it.front.lowercase().contains(qTrim) ||
                it.back.lowercase().contains(qTrim) ||
                it.codeBadge.lowercase().contains(qTrim) ||
                it.userNote.lowercase().contains(qTrim)
        }.take(20)
    }

    val matchedOral = remember(qTrim) {
        if (qTrim.length < 2) emptyList()
        else OralPrepBank.scenarios.filter {
            it.title.lowercase().contains(qTrim) ||
                it.briefing.lowercase().contains(qTrim) ||
                it.acsFocus.lowercase().contains(qTrim)
        }
    }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("search_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search regs, ACS codes, plates, notes…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).padding(end = 8.dp).testTag("global_search_input"),
            )
        }

        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (qTrim.isEmpty()) {
                    item {
                        Text(
                            text = "Offline index: ${state.questions.size} questions · ${state.flashcards.size} cards · ${ProcedurePlateBank.allPlates.size} plates · ${OralPrepBank.scenarios.size} oral briefs",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }

                if (matchedPlates.isNotEmpty()) {
                    item {
                        Text("Plates (${matchedPlates.size})", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    }
                    items(matchedPlates, key = { "sp_${it.id}" }) { plate ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenPlate(plate) },
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${plate.title} · ${plate.airportCode}", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(plate.minimumsLine, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (matchedQuestions.isNotEmpty()) {
                    item {
                        Text("Questions (${matchedQuestions.size})", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    }
                    items(matchedQuestions, key = { "sq_${it.id}" }) { q ->
                        val isOpen = expandedId == q.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { expandedId = if (isOpen) null else q.id },
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (q.acsCode.isNotBlank()) {
                                        StatusPill(q.acsCode, cs.primaryContainer, cs.onPrimaryContainer)
                                    }
                                    StatusPill(q.faaReference, cs.surfaceContainerHigh, cs.onSurfaceVariant)
                                }
                                Text(q.prompt, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                if (isOpen) {
                                    Text(
                                        text = "Answer: ${q.options().getOrElse(q.correctIndex) { "" }}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = ext.success,
                                    )
                                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                    if (q.userNote.isNotBlank()) {
                                        Text("Note: ${q.userNote}", style = MaterialTheme.typography.bodySmall, color = ext.warning)
                                    }
                                }
                            }
                        }
                    }
                }

                if (matchedCards.isNotEmpty()) {
                    item {
                        Text("Flashcards (${matchedCards.size})", style = MaterialTheme.typography.labelLarge, color = cs.secondary)
                    }
                    items(matchedCards, key = { "sc_${it.id}" }) { card ->
                        val isOpen = expandedId == card.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { expandedId = if (isOpen) null else card.id },
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(card.front, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                if (isOpen) {
                                    Text(card.back, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                    if (card.userNote.isNotBlank()) {
                                        Text("Note: ${card.userNote}", style = MaterialTheme.typography.bodySmall, color = ext.warning)
                                    }
                                }
                            }
                        }
                    }
                }

                if (matchedOral.isNotEmpty()) {
                    item {
                        Text("Oral Scenarios (${matchedOral.size})", style = MaterialTheme.typography.labelLarge, color = ext.warning)
                    }
                    items(matchedOral, key = { "so_${it.id}" }) { sc ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenOralPrep),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(sc.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(sc.acsFocus, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (qTrim.length >= 2 && matchedPlates.isEmpty() && matchedQuestions.isEmpty() && matchedCards.isEmpty() && matchedOral.isEmpty()) {
                    item {
                        Text(
                            text = "No offline matches for \"$query\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                }
            }
        }
    }
}
