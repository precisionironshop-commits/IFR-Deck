package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.BriefScreen
import com.example.ui.screens.CheckrideChecklistScreen
import com.example.ui.screens.ClearanceLabScreen
import com.example.ui.screens.EmergencyLabScreen
import com.example.ui.screens.FlashcardStudyScreen
import com.example.ui.screens.FlashcardsHubScreen
import com.example.ui.screens.HoldingTrainerScreen
import com.example.ui.screens.IfrCalculatorScreen
import com.example.ui.screens.OfflineScreen
import com.example.ui.screens.OralPrepScreen
import com.example.ui.screens.PlateViewerScreen
import com.example.ui.screens.PlatesHubScreen
import com.example.ui.screens.PracticeTestsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizResultScreen
import com.example.ui.screens.QuizSessionScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VorSimulatorScreen
import com.example.ui.screens.WeatherLabScreen

private object Routes {
    const val BRIEF = "brief"
    const val PLATES = "plates"
    const val TESTS = "tests"
    const val CARDS = "cards"
    const val PROGRESS = "progress"
    const val OFFLINE = "offline"
    const val PLATE_VIEWER = "plate_viewer"
    const val QUIZ_SESSION = "quiz_session"
    const val QUIZ_RESULT = "quiz_result"
    const val FLASHCARD_STUDY = "flashcard_study"
    const val HOLDING_TRAINER = "holding_trainer"
    const val VOR_SIM = "vor_sim"
    const val IFR_CALC = "ifr_calc"
    const val WEATHER_LAB = "weather_lab"
    const val ORAL_PREP = "oral_prep"
    const val CHECKRIDE_CHECKLIST = "checkride_checklist"
    const val CLEARANCE_LAB = "clearance_lab"
    const val EMERGENCY_LAB = "emergency_lab"
    const val SEARCH = "search"
}

private enum class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    BRIEF(Routes.BRIEF, R.string.nav_brief, Icons.Rounded.Flight, Icons.Outlined.Flight, "nav_brief"),
    PLATES(Routes.PLATES, R.string.nav_plates, Icons.Rounded.Map, Icons.Outlined.Map, "nav_plates"),
    TESTS(Routes.TESTS, R.string.nav_tests, Icons.Rounded.Assignment, Icons.Outlined.Assignment, "nav_tests"),
    CARDS(Routes.CARDS, R.string.nav_cards, Icons.Rounded.Style, Icons.Outlined.Style, "nav_cards"),
    PROGRESS(Routes.PROGRESS, R.string.nav_progress, Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_progress"),
}

@Composable
fun IfrDeckApp(
    viewModel: MainViewModel,
    dashboard: AppDashboardState,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.BRIEF

    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val activeDeck by viewModel.activeDeck.collectAsStateWithLifecycle()
    val selectedPlate by viewModel.selectedPlate.collectAsStateWithLifecycle()
    val sessionDetail by viewModel.selectedSessionDetail.collectAsStateWithLifecycle()
    val selectedCardFilter by viewModel.selectedCardFilter.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val disclaimerAccepted by viewModel.disclaimerAccepted.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it.message)
            viewModel.clearStatusMessage()
        }
    }

    val isTopLevelRoute = TopDestination.entries.any { it.route == currentRoute }
    val cs = MaterialTheme.colorScheme

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && isTopLevelRoute

        Scaffold(
            containerColor = cs.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevelRoute && !useRail) {
                    NavigationBar(
                        containerColor = cs.surfaceContainer,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = cs.primary,
                                    selectedTextColor = cs.primary,
                                    indicatorColor = cs.primaryContainer,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isTopLevelRoute) innerPadding else PaddingValues(0.dp)),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = cs.surfaceContainer,
                        modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = cs.primary,
                                    selectedTextColor = cs.primary,
                                    indicatorColor = cs.primaryContainer,
                                    unselectedIconColor = cs.onSurfaceVariant,
                                    unselectedTextColor = cs.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("rail_${dest.testTag}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.BRIEF,
                    ) {
                        composable(Routes.BRIEF) {
                            BriefScreen(
                                state = dashboard,
                                onStartQuick10 = {
                                    if (viewModel.startQuiz(QuizMode.QUICK_10)) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onStartMockExam = {
                                    if (viewModel.startQuiz(
                                            mode = QuizMode.EXAM_SIM,
                                            questionCount = dashboard.preferences.defaultExamLength,
                                        )
                                    ) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onStartMissedReview = {
                                    if (viewModel.startQuiz(QuizMode.MISSED_REVIEW, questionCount = 20)) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onStartDueFlashcards = {
                                    if (viewModel.startFlashcardDeck(null, FlashcardFilter.DUE)) {
                                        navController.navigate(Routes.FLASHCARD_STUDY)
                                    }
                                },
                                onOpenPlates = { navigateTab(Routes.PLATES) },
                                onOpenOffline = { navController.navigate(Routes.OFFLINE) },
                                onOpenCategoryDrill = { cat ->
                                    if (viewModel.startQuiz(QuizMode.CATEGORY_DRILL, category = cat, questionCount = 10)) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                                onOpenHoldingTrainer = { navController.navigate(Routes.HOLDING_TRAINER) },
                                onOpenVorSim = { navController.navigate(Routes.VOR_SIM) },
                                onOpenCalculator = { navController.navigate(Routes.IFR_CALC) },
                                onOpenWeatherLab = { navController.navigate(Routes.WEATHER_LAB) },
                                onOpenOralPrep = { navController.navigate(Routes.ORAL_PREP) },
                                onOpenCheckrideChecklist = { navController.navigate(Routes.CHECKRIDE_CHECKLIST) },
                                onOpenClearanceLab = { navController.navigate(Routes.CLEARANCE_LAB) },
                                onOpenEmergencyLab = { navController.navigate(Routes.EMERGENCY_LAB) },
                            )
                        }

                        composable(Routes.PLATES) {
                            PlatesHubScreen(
                                state = dashboard,
                                onOpenPlate = { plate ->
                                    viewModel.openPlate(plate)
                                    navController.navigate(Routes.PLATE_VIEWER)
                                },
                            )
                        }

                        composable(Routes.TESTS) {
                            PracticeTestsScreen(
                                state = dashboard,
                                onStartExamSim = { count, timed, immediate ->
                                    if (viewModel.startQuiz(
                                            mode = QuizMode.EXAM_SIM,
                                            questionCount = count,
                                            immediateFeedback = immediate,
                                            isTimed = timed,
                                        )
                                    ) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onStartCategoryDrill = { cat ->
                                    if (viewModel.startQuiz(QuizMode.CATEGORY_DRILL, category = cat, questionCount = 10)) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onStartMissedReview = {
                                    if (viewModel.startQuiz(QuizMode.MISSED_REVIEW, questionCount = 30)) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onStartBookmarkedReview = {
                                    if (viewModel.startQuiz(QuizMode.BOOKMARKED, questionCount = 30)) {
                                        navController.navigate(Routes.QUIZ_SESSION)
                                    }
                                },
                                onOpenSession = { sessionId ->
                                    viewModel.openSessionDetail(sessionId) {
                                        navController.navigate(Routes.QUIZ_RESULT)
                                    }
                                },
                            )
                        }

                        composable(Routes.CARDS) {
                            FlashcardsHubScreen(
                                state = dashboard,
                                selectedFilter = selectedCardFilter,
                                onSelectFilter = viewModel::setFlashcardFilter,
                                onStartDeck = { category, filter ->
                                    if (viewModel.startFlashcardDeck(category, filter)) {
                                        navController.navigate(Routes.FLASHCARD_STUDY)
                                    }
                                },
                            )
                        }

                        composable(Routes.PROGRESS) {
                            ProgressScreen(state = dashboard)
                        }

                        composable(Routes.OFFLINE) {
                            OfflineScreen(
                                state = dashboard,
                                onToggleStrictOffline = viewModel::setStrictOfflineMode,
                                onVerifyPacks = viewModel::verifyOfflinePacks,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetRotationMode = viewModel::setRotationMode,
                                onSetImmediateFeedbackDefault = viewModel::setImmediateFeedbackDefault,
                                onSetTimedExamDefault = viewModel::setTimedExamDefault,
                                onResetQuizHistory = viewModel::resetQuizHistory,
                                onResetFlashcards = viewModel::resetFlashcardProgress,
                                onExportBackupJson = viewModel::exportBackupJson,
                                onParseBackupJson = viewModel::parseBackupJson,
                                onApplyBackup = viewModel::applyBackup,
                                onStatusMessage = viewModel::reportStatusMessage,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.PLATE_VIEWER) {
                            val plate = selectedPlate
                            if (plate != null) {
                                PlateViewerScreen(
                                    plate = plate,
                                    bestScorePercent = dashboard.plateProgress[plate.id]?.bestScorePercent,
                                    rotationMode = dashboard.preferences.rotationMode,
                                    onCycleRotationMode = viewModel::cycleRotationMode,
                                    onMarkStudied = viewModel::markPlateStudied,
                                    onRecordTapFindScore = viewModel::recordPlateTapFindScore,
                                    onBack = { navController.popBackStack() },
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }

                        composable(Routes.CHECKRIDE_CHECKLIST) {
                            CheckrideChecklistScreen(
                                checkedIds = dashboard.preferences.checkedAcsIds,
                                onToggleItem = viewModel::toggleAcsChecklistItem,
                                onResetChecklist = viewModel::resetAcsChecklist,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.CLEARANCE_LAB) {
                            ClearanceLabScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.EMERGENCY_LAB) {
                            EmergencyLabScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.QUIZ_SESSION) {
                            val quiz = activeQuiz
                            if (quiz != null) {
                                QuizSessionScreen(
                                    quiz = quiz,
                                    onSelectAnswer = viewModel::selectAnswer,
                                    onToggleFlag = viewModel::toggleFlagQuestion,
                                    onToggleBookmark = viewModel::toggleQuestionBookmark,
                                    onSaveNote = viewModel::saveQuestionNote,
                                    onGoToQuestion = viewModel::goToQuestion,
                                    onPrevious = viewModel::previousQuestion,
                                    onNext = viewModel::nextQuestion,
                                    onFinish = {
                                        viewModel.finishQuiz {
                                            navController.navigate(Routes.QUIZ_RESULT) {
                                                popUpTo(Routes.QUIZ_SESSION) { inclusive = true }
                                            }
                                        }
                                    },
                                    onExit = {
                                        viewModel.abandonQuiz()
                                        navController.popBackStack()
                                    },
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }

                        composable(Routes.QUIZ_RESULT) {
                            val detail = sessionDetail
                            if (detail != null) {
                                QuizResultScreen(
                                    detail = detail,
                                    onDone = { navController.popBackStack() },
                                    onRetryMissed = {
                                        if (viewModel.startQuiz(QuizMode.MISSED_REVIEW, questionCount = 20)) {
                                            navController.navigate(Routes.QUIZ_SESSION) {
                                                popUpTo(Routes.QUIZ_RESULT) { inclusive = true }
                                            }
                                        }
                                    },
                                    onSaveNote = viewModel::saveQuestionNote,
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }

                        composable(Routes.FLASHCARD_STUDY) {
                            val deck = activeDeck
                            if (deck != null) {
                                FlashcardStudyScreen(
                                    deck = deck,
                                    previewInterval = viewModel::previewCardInterval,
                                    onFlip = viewModel::flipCurrentCard,
                                    onRate = viewModel::rateCurrentCard,
                                    onPrevious = viewModel::previousFlashcard,
                                    onToggleBookmark = viewModel::toggleFlashcardBookmark,
                                    onSaveNote = viewModel::saveFlashcardNote,
                                    onClose = {
                                        viewModel.closeFlashcardDeck()
                                        navController.popBackStack()
                                    },
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }

                        composable(Routes.HOLDING_TRAINER) {
                            HoldingTrainerScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.VOR_SIM) {
                            VorSimulatorScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.IFR_CALC) {
                            IfrCalculatorScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.WEATHER_LAB) {
                            WeatherLabScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.ORAL_PREP) {
                            OralPrepScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.SEARCH) {
                            SearchScreen(
                                state = dashboard,
                                onOpenPlate = { plate ->
                                    viewModel.openPlate(plate)
                                    navController.navigate(Routes.PLATE_VIEWER)
                                },
                                onOpenOralPrep = { navController.navigate(Routes.ORAL_PREP) },
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }

    if (disclaimerAccepted == false) {
        AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            ),
            containerColor = cs.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = stringResource(R.string.disclaimer_dialog_title),
                    tint = cs.primary,
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.disclaimer_dialog_title),
                    color = cs.onSurface,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.disclaimer_dialog_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::acceptDisclaimer,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("disclaimer_accept_button"),
                ) {
                    Text(text = stringResource(R.string.disclaimer_dialog_accept))
                }
            },
            modifier = Modifier.testTag("disclaimer_dialog"),
        )
    }
}
