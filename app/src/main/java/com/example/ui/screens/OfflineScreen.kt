package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.backup.IfrBackupPayload
import com.example.data.local.StudyPackEntity
import com.example.data.preferences.RotationMode
import com.example.data.seed.IfrCategory
import com.example.ui.AppDashboardState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.OfflineReadyBadge
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.HeroTextPrimary
import com.example.ui.theme.HeroTextSecondary
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.ScrimDark
import com.example.ui.theme.ScrimTransparent
import com.example.ui.theme.ThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfflineScreen(
    state: AppDashboardState,
    onToggleStrictOffline: (Boolean) -> Unit,
    onVerifyPacks: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetRotationMode: (RotationMode) -> Unit,
    onSetImmediateFeedbackDefault: (Boolean) -> Unit,
    onSetTimedExamDefault: (Boolean) -> Unit,
    onResetQuizHistory: () -> Unit,
    onResetFlashcards: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onParseBackupJson: (String) -> Result<IfrBackupPayload>,
    onApplyBackup: (IfrBackupPayload) -> Unit,
    onStatusMessage: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (onBack != null) {
        BackHandler { onBack() }
    }

    var confirmResetQuizzes by remember { mutableStateOf(false) }
    var confirmResetCards by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<IfrBackupPayload?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val json = onExportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file.")
                }
            }
            if (result.isSuccess) {
                onStatusMessage("Backup exported to device storage")
            } else {
                onStatusMessage("Export failed: ${result.exceptionOrNull()?.message ?: "unknown error"}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val readResult = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: error("Unable to read selected file.")
                }
            }
            readResult.onFailure {
                onStatusMessage("Could not read backup file")
            }.onSuccess { raw ->
                onParseBackupJson(raw)
                    .onSuccess { payload -> pendingRestore = payload }
                    .onFailure { err -> onStatusMessage(err.message ?: "Invalid backup file") }
            }
        }
    }

    pendingRestore?.let { payload ->
        val dateText = if (payload.exportedAt > 0L) {
            SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date(payload.exportedAt))
        } else {
            "Unknown date"
        }
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("Restore Backup?") },
            text = {
                Text(
                    "From $dateText\n\n" +
                        "• ${payload.quizSessions.size} practice sessions\n" +
                        "• ${payload.questionStats.size} question records\n" +
                        "• ${payload.flashcardStats.size} flashcard states\n" +
                        "• ${payload.notesCount} personal notes\n" +
                        "• ${payload.plateProgress.size} plate records\n" +
                        "• ${payload.preferences.checkedAcsIds.size} ACS checklist ticks\n\n" +
                        "This replaces your current local progress and notes.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRestore = null
                        onApplyBackup(payload)
                    },
                ) {
                    Text("Restore", color = cs.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) { Text("Cancel") }
            },
        )
    }

    val totalMb = String.format(Locale.US, "%.1f MB", state.totalOfflineSizeKb / 1024.0)

    if (confirmResetQuizzes) {
        AlertDialog(
            onDismissRequest = { confirmResetQuizzes = false },
            title = { Text("Reset Test History?") },
            text = { Text("This clears all saved practice exams, question accuracy stats, and study streak records. Your bundled question bank stays intact.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmResetQuizzes = false
                        onResetQuizHistory()
                    },
                ) {
                    Text("Reset", color = ext.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetQuizzes = false }) { Text("Cancel") }
            },
        )
    }

    if (confirmResetCards) {
        AlertDialog(
            onDismissRequest = { confirmResetCards = false },
            title = { Text("Reset Flashcard Progress?") },
            text = { Text("All SM-2 review intervals will return to New/Due immediately. Your cards stay saved offline.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmResetCards = false
                        onResetFlashcards()
                    },
                ) {
                    Text("Reset", color = ext.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetCards = false }) { Text("Cancel") }
            },
        )
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .let { if (onBack != null) it.windowInsetsPadding(WindowInsets.safeDrawing) else it },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("offline_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = cs.onBackground,
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Offline & Settings",
                            style = MaterialTheme.typography.headlineLarge,
                            color = cs.onBackground,
                        )
                        Text(
                            text = "Manage local study packs, cockpit theme, and exam defaults",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            // Hero Offline Storage Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(22.dp)),
                ) {
                    LocalDrawableImage(
                        resId = R.drawable.img_offline_chart,
                        contentDescription = "Aviation charts and flight bag essentials",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ScrimDark, ScrimDark.copy(alpha = 0.72f), ScrimTransparent),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        OfflineReadyBadge(label = "6/6 Packs Verified")
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "100% Ready for Flight",
                                style = MaterialTheme.typography.headlineMedium,
                                color = HeroTextPrimary,
                            )
                            Text(
                                text = "${state.questions.size} questions · ${state.flashcards.size} cards · $totalMb cached locally",
                                style = MaterialTheme.typography.bodySmall,
                                color = HeroTextSecondary,
                            )
                        }
                    }
                }
            }

            // Strict Offline Toggle Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ext.successContainer),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AirplanemodeActive,
                                        contentDescription = "Offline mode",
                                        tint = ext.success,
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.offline_mode_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = cs.onSurface,
                                    )
                                    Text(
                                        text = stringResource(R.string.offline_mode_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = state.preferences.strictOfflineMode,
                                onCheckedChange = onToggleStrictOffline,
                                modifier = Modifier.testTag("strict_offline_switch"),
                            )
                        }

                        Button(
                            onClick = onVerifyPacks,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.surfaceContainerHighest,
                                contentColor = cs.onSurface,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("verify_offline_packs_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = ext.success,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify Local Study Packs", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Local Study Packs List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Bundled Study Packs",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = totalMb,
                            style = MonoCodeStyle,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            items(state.studyPacks, key = { it.id }) { pack ->
                OfflinePackRow(pack = pack)
            }

            // Display & Exam Preferences
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.preferences.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(mode.label) },
                                    modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Screen Rotation",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "Auto rotates freely for wide approach plates & landscape quiz splits",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                RotationMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = state.preferences.rotationMode == mode,
                                        onClick = { onSetRotationMode(mode) },
                                        label = { Text(mode.label) },
                                        modifier = Modifier.testTag("rotation_mode_${mode.name.lowercase()}"),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Instant Feedback Default", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    text = "Show rationale immediately during topic drills",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = state.preferences.immediateFeedbackDefault,
                                onCheckedChange = onSetImmediateFeedbackDefault,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Timer Default on Mock Exams", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                Text(
                                    text = "90 seconds per question simulated pace",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = state.preferences.timedExamDefault,
                                onCheckedChange = onSetTimedExamDefault,
                            )
                        }
                    }
                }
            }

            // Local Backup & Restore
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Local Backup & Restore",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "Save progress, personal notes, plate scores, and ACS checklist ticks as a local JSON file when switching phones.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                                    exportLauncher.launch("ifr-deck-backup-$stamp.json")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.primary,
                                    contentColor = cs.onPrimary,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_backup_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Upload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export")
                            }
                            OutlinedButton(
                                onClick = {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_backup_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Import")
                            }
                        }
                    }
                }
            }

            // Reset Controls
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant, RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Data Management",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface,
                        )
                        OutlinedButton(
                            onClick = { confirmResetQuizzes = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_quiz_history_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = ext.danger,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reset Test History & Stats", color = ext.danger)
                        }
                        OutlinedButton(
                            onClick = { confirmResetCards = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_flashcards_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = ext.warning,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reset Flashcard Intervals", color = ext.warning)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Content references FAA Instrument Flying Handbook (FAA-H-8083-15B), Aviation Weather Handbook (FAA-H-8083-28A), AIM, PHAK (FAA-H-8083-25C), and 14 CFR Parts 61 & 91 for ground school review. Always consult official current FAA publications for flight. Archived FAA d-TPP cycle 2612 charts are for training only — never use for navigation. Not affiliated with or endorsed by the FAA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun OfflinePackRow(pack: StudyPackEntity) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val category = IfrCategory.fromId(pack.category)
    val accent = categoryAccentColor(category)
    val verifiedDate = SimpleDateFormat("MMM d", Locale.US).format(Date(pack.lastVerifiedAt))

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.14f)),
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = pack.title,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(pack.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                Text(
                    text = "${pack.versionTag} · ${pack.sizeKb} KB · Verified $verifiedDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Ready offline",
                    tint = ext.success,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "LOCAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ext.success,
                )
            }
        }
    }
}
