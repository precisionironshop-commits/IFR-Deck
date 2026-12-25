package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenLockLandscape
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.preferences.RotationMode
import com.example.data.seed.NormalizedRect
import com.example.data.seed.PlateInteractiveData
import com.example.data.seed.PlateSection
import com.example.data.seed.ProcedurePlate
import com.example.ui.components.CleanProcedurePlateView
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoCodeStyle

private enum class PlateMode(val label: String) {
    EXPLORE("Explore"),
    FIND("Find"),
    BRIEF("Brief"),
}

@Composable
fun PlateViewerScreen(
    plate: ProcedurePlate,
    bestScorePercent: Int?,
    rotationMode: RotationMode,
    onCycleRotationMode: () -> Unit,
    onMarkStudied: (String) -> Unit,
    onRecordTapFindScore: (plateId: String, correct: Int, total: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors

    var isFullscreen by remember { mutableStateOf(false) }
    var nightPlate by remember { mutableStateOf(false) }
    var mode by remember(plate.id) { mutableStateOf(PlateMode.EXPLORE) }

    // Pan/zoom state shared smoothly between split & fullscreen
    var scale by remember(plate.id) { mutableFloatStateOf(1f) }
    var offsetX by remember(plate.id) { mutableFloatStateOf(0f) }
    var offsetY by remember(plate.id) { mutableFloatStateOf(0f) }

    // Explore state
    val exploreItems = remember(plate.id) { PlateInteractiveData.exploreItems(plate) }
    var selectedSection by remember(plate.id) { mutableStateOf(PlateSection.BRIEFING) }
    var selectedExploreItem by remember(plate.id) { mutableStateOf(exploreItems.firstOrNull()) }

    // Tap-to-Find state
    val findTasks = remember(plate.id) { PlateInteractiveData.tapFindTasks(plate) }
    var findIndex by remember(plate.id) { mutableIntStateOf(0) }
    var findResult by remember(plate.id) { mutableStateOf<Boolean?>(null) }
    var missTapNorm by remember(plate.id) { mutableStateOf<Offset?>(null) }
    var findCorrectCount by remember(plate.id) { mutableIntStateOf(0) }
    var findComplete by remember(plate.id) { mutableStateOf(false) }

    // Guided Brief state
    val briefSteps = remember(plate.id) { PlateInteractiveData.briefSteps(plate) }
    var briefIndex by remember(plate.id) { mutableIntStateOf(0) }
    var briefRevealed by remember(plate.id) { mutableStateOf(false) }
    var briefDone by remember(plate.id) { mutableStateOf(false) }

    BackHandler {
        if (isFullscreen) isFullscreen = false else onBack()
    }

    LaunchedEffect(plate.id) {
        onMarkStudied(plate.id)
    }

    val resetZoom = {
        scale = 1f
        offsetX = 0f
        offsetY = 0f
    }

    // Decide highlight rect & color on the unobstructed chart
    val highlightRect: NormalizedRect?
    val highlightColor: Color
    when (mode) {
        PlateMode.EXPLORE -> {
            highlightRect = if (isFullscreen) null else (selectedExploreItem?.rect ?: PlateInteractiveData.sectionRect(selectedSection))
            highlightColor = cs.primary
        }
        PlateMode.FIND -> {
            if (!findComplete && findResult != null && findTasks.isNotEmpty()) {
                highlightRect = findTasks[findIndex].targetRect
                highlightColor = if (findResult == true) ext.success else ext.warning
            } else {
                highlightRect = null
                highlightColor = cs.primary
            }
        }
        PlateMode.BRIEF -> {
            highlightRect = if (isFullscreen) null else briefSteps.getOrNull(briefIndex)?.rect
            highlightColor = if (briefRevealed) ext.success else cs.secondary
        }
    }

    val handlePlateTap: (Float, Float) -> Unit = { nx, ny ->
        when (mode) {
            PlateMode.EXPLORE -> {
                val hitItem = exploreItems.firstOrNull { it.rect.contains(nx, ny, pad = 0.02f) }
                if (hitItem != null) {
                    selectedSection = hitItem.section
                    selectedExploreItem = hitItem
                } else {
                    val sec = PlateInteractiveData.sectionAt(nx, ny)
                    selectedSection = sec
                    selectedExploreItem = exploreItems.firstOrNull { it.section == sec }
                }
            }
            PlateMode.FIND -> {
                if (!findComplete && findResult == null && findTasks.isNotEmpty()) {
                    val target = findTasks[findIndex]
                    val hit = target.targetRect.contains(nx, ny, pad = 0.045f)
                    findResult = hit
                    if (hit) {
                        findCorrectCount++
                        missTapNorm = null
                    } else {
                        missTapNorm = Offset(nx, ny)
                    }
                }
            }
            PlateMode.BRIEF -> {
                briefRevealed = true
            }
        }
    }

    val handleTransform: (Float, Float, Float) -> Unit = { zoom, panX, panY ->
        val next = (scale * zoom).coerceIn(1f, 3.0f)
        scale = next
        if (next > 1.01f) {
            val maxPan = (next - 1f) * 340f
            offsetX = (offsetX + panX).coerceIn(-maxPan, maxPan)
            offsetY = (offsetY + panY).coerceIn(-maxPan * 1.4f, maxPan * 1.4f)
        } else {
            offsetX = 0f
            offsetY = 0f
        }
    }

    val handleDoubleTap: (Float, Float) -> Unit = { _, _ ->
        if (scale > 1.25f) {
            resetZoom()
        } else {
            scale = 2.0f
            offsetX = 0f
            offsetY = 0f
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Compact Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { if (isFullscreen) isFullscreen = false else onBack() },
                modifier = Modifier.testTag("plate_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plate.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = if (plate.id == "plate_enroute_l14") {
                        "${plate.airportCode} · Low Enroute Study Diagram"
                    } else {
                        "${plate.airportCode} · FAA d-TPP 2612 · Study Only"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
            if (scale > 1.08f) {
                IconButton(onClick = resetZoom, modifier = Modifier.testTag("plate_reset_zoom")) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset zoom", tint = cs.primary)
                }
            }
            IconButton(
                onClick = onCycleRotationMode,
                modifier = Modifier.testTag("plate_rotation_toggle_button"),
            ) {
                val rotIcon = when (rotationMode) {
                    RotationMode.AUTO -> Icons.Rounded.ScreenRotation
                    RotationMode.LANDSCAPE -> Icons.Rounded.ScreenLockLandscape
                    RotationMode.PORTRAIT -> Icons.Rounded.ScreenLockPortrait
                }
                Icon(
                    imageVector = rotIcon,
                    contentDescription = "Screen rotation: ${rotationMode.label}. Tap to switch.",
                    tint = if (rotationMode == RotationMode.AUTO) cs.onBackground else cs.primary,
                )
            }
            IconButton(
                onClick = { nightPlate = !nightPlate },
                modifier = Modifier.testTag("plate_theme_toggle_button"),
            ) {
                Icon(
                    imageVector = if (nightPlate) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (nightPlate) "Switch to paper chart" else "Switch to night plate",
                    tint = cs.onBackground,
                )
            }
            IconButton(
                onClick = { isFullscreen = !isFullscreen },
                modifier = Modifier.testTag("plate_fullscreen_toggle"),
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                    contentDescription = if (isFullscreen) "Exit fullscreen" else "Expand chart fullscreen",
                    tint = if (isFullscreen) cs.primary else cs.onBackground,
                )
            }
        }

        // Main Split or Fullscreen Content
        if (isFullscreen) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                CleanProcedurePlateView(
                    plate = plate,
                    nightMode = nightPlate,
                    scale = scale,
                    offsetX = offsetX,
                    offsetY = offsetY,
                    highlightRect = null,
                    missTapNormalized = null,
                    onTransform = handleTransform,
                    onTapNormalized = { _, _ -> },
                    onDoubleTap = handleDoubleTap,
                    modifier = Modifier.fillMaxHeight(),
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = cs.surfaceContainerHigh.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                ) {
                    Text(
                        text = "Pinch or double-tap to zoom · ${String.format("%.1f", scale)}×",
                        style = MonoCodeStyle,
                        color = cs.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val wideLayout = maxWidth >= 600.dp || (maxWidth > maxHeight && maxWidth >= 480.dp)
                val panelShape = if (wideLayout) {
                    RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
                } else {
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                }

                LaunchedEffect(wideLayout) {
                    if (scale > 1.01f) {
                        val maxPan = (scale - 1f) * 340f
                        offsetX = offsetX.coerceIn(-maxPan, maxPan)
                        offsetY = offsetY.coerceIn(-maxPan * 1.4f, maxPan * 1.4f)
                    }
                }

                val chartPane: @Composable (Modifier) -> Unit = { paneMod ->
                    Box(
                        modifier = paneMod
                            .background(cs.surfaceContainerLowest)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CleanProcedurePlateView(
                            plate = plate,
                            nightMode = nightPlate,
                            scale = scale,
                            offsetX = offsetX,
                            offsetY = offsetY,
                            highlightRect = highlightRect,
                            highlightColor = highlightColor,
                            missTapNormalized = if (mode == PlateMode.FIND) missTapNorm else null,
                            onTransform = handleTransform,
                            onTapNormalized = handlePlateTap,
                            onDoubleTap = handleDoubleTap,
                            modifier = Modifier.fillMaxHeight(),
                        )
                    }
                }

                val controlPane: @Composable (Modifier) -> Unit = { paneMod ->
                    Surface(
                        color = cs.surface,
                        modifier = paneMod
                            .border(1.dp, cs.outlineVariant, panelShape),
                        shape = panelShape,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Mode Switcher: Explore | Find | Brief
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                PlateMode.entries.forEachIndexed { idx, m ->
                                    SegmentedButton(
                                        selected = mode == m,
                                        onClick = {
                                            mode = m
                                            missTapNorm = null
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = PlateMode.entries.size),
                                        label = { Text(m.label) },
                                        modifier = Modifier.testTag("plate_mode_${m.name.lowercase()}"),
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                when (mode) {
                                    PlateMode.EXPLORE -> {
                                        ExplorePlatePanel(
                                            selectedSection = selectedSection,
                                            selectedItem = selectedExploreItem,
                                            itemsInSection = exploreItems.filter { it.section == selectedSection },
                                            onSelectSection = { sec ->
                                                selectedSection = sec
                                                selectedExploreItem = exploreItems.firstOrNull { it.section == sec }
                                            },
                                            onSelectItem = { item ->
                                                selectedExploreItem = item
                                            },
                                        )
                                    }
                                    PlateMode.FIND -> {
                                        TapFindPlatePanel(
                                            tasks = findTasks,
                                            currentIndex = findIndex,
                                            lastHitResult = findResult,
                                            correctCount = findCorrectCount,
                                            isComplete = findComplete,
                                            bestScorePercent = bestScorePercent,
                                            onNext = {
                                                missTapNorm = null
                                                if (findIndex < findTasks.lastIndex) {
                                                    findIndex++
                                                    findResult = null
                                                } else {
                                                    findComplete = true
                                                    onRecordTapFindScore(plate.id, findCorrectCount, findTasks.size)
                                                }
                                            },
                                            onRestart = {
                                                findIndex = 0
                                                findResult = null
                                                missTapNorm = null
                                                findCorrectCount = 0
                                                findComplete = false
                                            },
                                        )
                                    }
                                    PlateMode.BRIEF -> {
                                        GuidedBriefPlatePanel(
                                            steps = briefSteps,
                                            currentIndex = briefIndex,
                                            revealed = briefRevealed,
                                            completed = briefDone,
                                            onReveal = { briefRevealed = true },
                                            onPrev = {
                                                if (briefIndex > 0) {
                                                    briefIndex--
                                                    briefRevealed = false
                                                }
                                            },
                                            onNext = {
                                                if (briefIndex < briefSteps.lastIndex) {
                                                    briefIndex++
                                                    briefRevealed = false
                                                }
                                            },
                                            onMarkBriefed = {
                                                briefDone = true
                                                onMarkStudied(plate.id)
                                                mode = PlateMode.FIND
                                            },
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }

                if (wideLayout) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        chartPane(Modifier.weight(0.55f).fillMaxHeight())
                        controlPane(Modifier.weight(0.45f).fillMaxHeight())
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        chartPane(Modifier.weight(0.56f).fillMaxWidth())
                        controlPane(Modifier.weight(0.44f).fillMaxWidth())
                    }
                }
            }
        }
    }
}
