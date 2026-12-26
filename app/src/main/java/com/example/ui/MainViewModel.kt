package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupSerializer
import com.example.data.backup.IfrBackupPayload
import com.example.data.local.FlashcardEntity
import com.example.data.local.PlateProgressEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizSessionEntity
import com.example.data.local.StudyActivityEntity
import com.example.data.local.StudyPackEntity
import com.example.data.preferences.PreferencesManager
import com.example.data.preferences.RotationMode
import com.example.data.preferences.UserPreferences
import com.example.data.repository.CardRating
import com.example.data.repository.IfrRepository
import com.example.data.repository.QuizSubmissionAnswer
import com.example.data.repository.SessionDetail
import com.example.data.repository.Sm2Result
import com.example.data.seed.AcsCodes
import com.example.data.seed.IfrCategory
import com.example.data.seed.ProcedurePlate
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainViewModel(
    private val repository: IfrRepository,
    private val preferencesManager: PreferencesManager,
) : ViewModel() {

    private val _activeQuiz = MutableStateFlow<ActiveQuizState?>(null)
    private val _activeDeck = MutableStateFlow<ActiveDeckState?>(null)
    private val _selectedPlate = MutableStateFlow<ProcedurePlate?>(null)
    private val _selectedSessionDetail = MutableStateFlow<SessionDetail?>(null)
    private val _selectedCardFilter = MutableStateFlow(FlashcardFilter.ALL)
    private val _statusMessage = MutableStateFlow<VerificationBanner?>(null)

    private var timerJob: Job? = null

    private data class RawDbSnapshot(
        val questions: List<QuestionEntity>,
        val flashcards: List<FlashcardEntity>,
        val sessions: List<QuizSessionEntity>,
        val packs: List<StudyPackEntity>,
        val activity: List<StudyActivityEntity>,
    )

    private val dbSnapshot = combine(
        repository.allQuestions,
        repository.allFlashcards,
        repository.allSessions,
        repository.allStudyPacks,
        repository.recentActivity,
    ) { questions, flashcards, sessions, packs, activity ->
        RawDbSnapshot(questions, flashcards, sessions, packs, activity)
    }

    val dashboardState: StateFlow<AppDashboardState> = combine(
        dbSnapshot,
        repository.allPlateProgress,
        preferencesManager.preferencesFlow,
    ) { raw, plates, prefs ->
        buildDashboard(raw, plates, prefs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppDashboardState(),
    )

    val activeQuiz: StateFlow<ActiveQuizState?> = _activeQuiz
    val activeDeck: StateFlow<ActiveDeckState?> = _activeDeck
    val selectedPlate: StateFlow<ProcedurePlate?> = _selectedPlate
    val selectedSessionDetail: StateFlow<SessionDetail?> = _selectedSessionDetail
    val selectedCardFilter: StateFlow<FlashcardFilter> = _selectedCardFilter
    val statusMessage: StateFlow<VerificationBanner?> = _statusMessage

    val disclaimerAccepted: StateFlow<Boolean?> = preferencesManager.preferencesFlow
        .map<UserPreferences, Boolean?> { it.disclaimerAccepted }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    private fun buildDashboard(
        raw: RawDbSnapshot,
        plateList: List<PlateProgressEntity>,
        prefs: UserPreferences,
    ): AppDashboardState {
        val now = System.currentTimeMillis()
        val questionsByCat = raw.questions.groupBy { it.category }
        val cardsByCat = raw.flashcards.groupBy { it.category }

        val categoryStats = IfrCategory.entries.map { cat ->
            val qList = questionsByCat[cat.id].orEmpty()
            val cList = cardsByCat[cat.id].orEmpty()
            val seenTotal = qList.sumOf { it.timesSeen }
            val correctTotal = qList.sumOf { it.timesCorrect }
            val accuracy = if (seenTotal > 0) ((correctTotal.toFloat() / seenTotal) * 100f).roundToInt() else 0
            val due = cList.count { it.dueAtMillis <= now }
            val mastered = cList.count { it.repetitions >= 2 && it.intervalDays >= 3 }
            CategoryStats(
                category = cat,
                totalQuestions = qList.size,
                answeredQuestions = qList.count { it.timesSeen > 0 },
                correctCount = correctTotal,
                seenCount = seenTotal,
                accuracyPercent = accuracy,
                totalCards = cList.size,
                dueCards = due,
                masteredCards = mastered,
            )
        }

        val totalSeen = raw.questions.sumOf { it.timesSeen }
        val totalCorrect = raw.questions.sumOf { it.timesCorrect }
        val overallAccuracy = if (totalSeen > 0) ((totalCorrect.toFloat() / totalSeen) * 100f).roundToInt() else 0

        val totalQuestions = raw.questions.size
        val answeredUnique = raw.questions.count { it.timesSeen > 0 }
        val coverageRatio = if (totalQuestions > 0) answeredUnique.toFloat() / totalQuestions else 0f

        val dueCards = raw.flashcards.count { it.dueAtMillis <= now }
        val masteredCards = raw.flashcards.count { it.repetitions >= 2 && it.intervalDays >= 3 }
        val learningCards = raw.flashcards.count { it.lastReviewedAt > 0L && !(it.repetitions >= 2 && it.intervalDays >= 3) }
        val cardMasteryRatio = if (raw.flashcards.isNotEmpty()) masteredCards.toFloat() / raw.flashcards.size else 0f

        // Readiness blends accuracy (60%), question bank coverage (25%), and flashcard mastery (15%)
        val readiness = if (totalSeen == 0 && raw.flashcards.all { it.lastReviewedAt == 0L }) {
            0
        } else {
            ((overallAccuracy * 0.60f) + (coverageRatio * 100f * 0.25f) + (cardMasteryRatio * 100f * 0.15f))
                .roundToInt()
                .coerceIn(0, 100)
        }

        val bestScore = raw.sessions
            .filter { it.totalQuestions > 0 }
            .maxOfOrNull { ((it.correctCount.toFloat() / it.totalQuestions) * 100f).roundToInt() }

        val recentScores = raw.sessions
            .take(10)
            .reversed()
            .filter { it.totalQuestions > 0 }
            .map { ((it.correctCount.toFloat() / it.totalQuestions) * 100f).roundToInt() }

        val activityMap = raw.activity.associateBy { it.dayKey }
        val last7Days = (-6..0).map { offset ->
            val key = IfrRepository.todayKey(offset)
            val act = activityMap[key]
            DayActivityBar(
                dayKey = key,
                label = IfrRepository.formatShortDay(key),
                totalActions = (act?.questionsAnswered ?: 0) + (act?.cardsReviewed ?: 0),
                isToday = offset == 0,
            )
        }
        val todayAct = activityMap[IfrRepository.todayKey(0)]

        val plateMap = plateList.associateBy { it.plateId }
        val acsGroups = raw.questions.groupBy { AcsCodes.taskPrefix(it.acsCode.ifBlank { AcsCodes.forQuestion(it.id) }) }
        val acsStats = AcsCodes.areas.mapNotNull { area ->
            val qList = acsGroups[area.prefix].orEmpty()
            if (qList.isEmpty()) null
            else {
                val seenTotal = qList.sumOf { it.timesSeen }
                val correctTotal = qList.sumOf { it.timesCorrect }
                val acc = if (seenTotal > 0) ((correctTotal.toFloat() / seenTotal) * 100f).roundToInt() else 0
                AcsStatRow(
                    prefix = area.prefix,
                    title = area.areaTitle,
                    totalQuestions = qList.size,
                    seenCount = seenTotal,
                    correctCount = correctTotal,
                    accuracyPercent = acc,
                )
            }
        }.sortedWith(compareBy<AcsStatRow> { if (it.seenCount == 0) 1 else 0 }.thenBy { it.accuracyPercent })

        return AppDashboardState(
            isLoaded = raw.questions.isNotEmpty(),
            questions = raw.questions,
            flashcards = raw.flashcards,
            sessions = raw.sessions,
            studyPacks = raw.packs,
            recentActivity = raw.activity,
            plateProgress = plateMap,
            platesStudiedCount = plateList.count { it.studiedAt > 0L },
            platesPassedCount = plateList.count { it.attempts > 0 && it.bestScorePercent >= 80 },
            categoryStats = categoryStats,
            acsStats = acsStats,
            missedQuestionsCount = raw.questions.count { it.lastAnsweredCorrect == false },
            bookmarkedQuestionsCount = raw.questions.count { it.isBookmarked },
            totalQuestionsAnswered = totalSeen,
            overallAccuracyPercent = overallAccuracy,
            readinessPercent = readiness,
            bestMockScorePercent = bestScore,
            totalStudySeconds = raw.activity.sumOf { it.studySeconds },
            dueCardsCount = dueCards,
            learningCardsCount = learningCards,
            masteredCardsCount = masteredCards,
            streakDays = IfrRepository.computeStreak(raw.activity),
            todayQuestionsAnswered = todayAct?.questionsAnswered ?: 0,
            todayCardsReviewed = todayAct?.cardsReviewed ?: 0,
            last7Days = last7Days,
            recentSessionScores = recentScores,
            totalOfflineSizeKb = raw.packs.sumOf { it.sizeKb },
            preferences = prefs,
        )
    }

    // ==================== QUIZ ACTIONS ====================

    fun startQuiz(
        mode: QuizMode,
        category: IfrCategory? = null,
        questionCount: Int = 10,
        immediateFeedback: Boolean? = null,
        isTimed: Boolean? = null,
    ): Boolean {
        val state = dashboardState.value
        val pool = when (mode) {
            QuizMode.CATEGORY_DRILL -> {
                if (category != null) state.questions.filter { it.category == category.id }
                else state.questions
            }
            QuizMode.MISSED_REVIEW -> state.questions.filter { it.lastAnsweredCorrect == false }
            QuizMode.BOOKMARKED -> state.questions.filter { it.isBookmarked }
            QuizMode.QUICK_10, QuizMode.EXAM_SIM -> state.questions
        }
        if (pool.isEmpty()) {
            showStatus("No questions match this drill yet.")
            return false
        }

        val selected = when (mode) {
            QuizMode.QUICK_10 -> pool.shuffled().take(10)
            QuizMode.EXAM_SIM -> pool.shuffled().take(questionCount.coerceAtMost(pool.size))
            else -> pool.shuffled().take(questionCount.coerceAtMost(pool.size))
        }

        val useImmediate = immediateFeedback ?: when (mode) {
            QuizMode.EXAM_SIM -> false
            else -> state.preferences.immediateFeedbackDefault
        }
        val useTimed = isTimed ?: (mode == QuizMode.EXAM_SIM && state.preferences.timedExamDefault)
        // FAA Written pace is roughly 2.5 minutes per question (use 90s/question for punchy practice sim)
        val timeLimit = if (useTimed) selected.size * 90 else 0

        val title = when (mode) {
            QuizMode.EXAM_SIM -> "Mock Exam (${selected.size} Q)"
            QuizMode.QUICK_10 -> "Quick 10 Drill"
            QuizMode.CATEGORY_DRILL -> category?.title ?: "Topic Drill"
            QuizMode.MISSED_REVIEW -> "Missed Review"
            QuizMode.BOOKMARKED -> "Bookmarked Questions"
        }

        val optionOrders = selected.associate { q ->
            q.id to listOf(0, 1, 2, 3).shuffled()
        }

        _activeQuiz.value = ActiveQuizState(
            mode = mode,
            title = title,
            categoryFilter = category?.id ?: "",
            questions = selected,
            optionOrders = optionOrders,
            immediateFeedback = useImmediate,
            isTimed = useTimed,
            elapsedSeconds = 0,
            timeLimitSeconds = timeLimit,
        )
        startTimer()
        return true
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeQuiz.value ?: break
                if (current.isSubmitting) break
                val nextElapsed = current.elapsedSeconds + 1
                _activeQuiz.value = current.copy(elapsedSeconds = nextElapsed)
                if (current.isTimed && current.timeLimitSeconds > 0 && nextElapsed >= current.timeLimitSeconds) {
                    finishQuizInternal()
                    break
                }
            }
        }
    }

    fun selectAnswer(questionId: String, optionIndex: Int) {
        val current = _activeQuiz.value ?: return
        if (current.immediateFeedback && current.answers.containsKey(questionId)) return
        val question = current.questions.firstOrNull { it.id == questionId } ?: return
        _activeQuiz.update { state ->
            state?.copy(answers = state.answers + (questionId to optionIndex))
        }
        if (current.immediateFeedback) {
            viewModelScope.launch {
                repository.recordSingleQuestionAnswer(questionId, optionIndex == question.correctIndex)
            }
        }
    }

    fun toggleFlagQuestion(questionId: String) {
        _activeQuiz.update { state ->
            if (state == null) null
            else {
                val updated = if (questionId in state.flaggedIds) {
                    state.flaggedIds - questionId
                } else {
                    state.flaggedIds + questionId
                }
                state.copy(flaggedIds = updated)
            }
        }
    }

    fun toggleQuestionBookmark(questionId: String) {
        val currentBookmarked = dashboardState.value.questions
            .firstOrNull { it.id == questionId }?.isBookmarked ?: false
        val newValue = !currentBookmarked
        viewModelScope.launch {
            repository.toggleQuestionBookmark(questionId, newValue)
        }
        // Keep activeQuiz snapshot immediately responsive
        _activeQuiz.update { state ->
            state?.copy(
                questions = state.questions.map { q ->
                    if (q.id == questionId) q.copy(isBookmarked = newValue) else q
                }
            )
        }
    }

    fun saveQuestionNote(questionId: String, note: String) {
        val cleaned = note.trim()
        viewModelScope.launch {
            repository.saveQuestionNote(questionId, cleaned)
        }
        _activeQuiz.update { state ->
            state?.copy(
                questions = state.questions.map { q ->
                    if (q.id == questionId) q.copy(userNote = cleaned) else q
                },
            )
        }
        _selectedSessionDetail.update { detail ->
            detail?.copy(
                items = detail.items.map { item ->
                    if (item.question.id == questionId) item.copy(question = item.question.copy(userNote = cleaned)) else item
                },
            )
        }
    }

    fun goToQuestion(index: Int) {
        _activeQuiz.update { state ->
            if (state == null) null
            else state.copy(currentIndex = index.coerceIn(0, state.questions.lastIndex.coerceAtLeast(0)))
        }
    }

    fun nextQuestion() {
        val state = _activeQuiz.value ?: return
        if (state.currentIndex < state.questions.lastIndex) {
            _activeQuiz.value = state.copy(currentIndex = state.currentIndex + 1)
        }
    }

    fun previousQuestion() {
        val state = _activeQuiz.value ?: return
        if (state.currentIndex > 0) {
            _activeQuiz.value = state.copy(currentIndex = state.currentIndex - 1)
        }
    }

    fun finishQuiz(onResultReady: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = finishQuizInternal()
            if (sessionId != null) {
                onResultReady(sessionId)
            }
        }
    }

    private suspend fun finishQuizInternal(): Long? {
        timerJob?.cancel()
        val quiz = _activeQuiz.value ?: return null
        if (quiz.isSubmitting) return null
        _activeQuiz.value = quiz.copy(isSubmitting = true)

        val submissionAnswers = quiz.questions.map { q ->
            val selected = quiz.answers[q.id] ?: -1
            QuizSubmissionAnswer(
                questionId = q.id,
                selectedIndex = selected,
                isCorrect = selected == q.correctIndex,
                isFlagged = q.id in quiz.flaggedIds,
            )
        }
        val sessionId = repository.saveCompletedSession(
            mode = quiz.mode.name,
            title = quiz.title,
            categoryFilter = quiz.categoryFilter,
            durationSeconds = quiz.elapsedSeconds.coerceAtLeast(1),
            isTimed = quiz.isTimed,
            answers = submissionAnswers,
            alreadyRecordedIndividually = quiz.immediateFeedback,
        )
        _selectedSessionDetail.value = repository.loadSessionDetail(sessionId)
        _activeQuiz.value = null
        return sessionId
    }

    fun abandonQuiz() {
        timerJob?.cancel()
        _activeQuiz.value = null
    }

    fun openSessionDetail(sessionId: Long, onLoaded: () -> Unit) {
        viewModelScope.launch {
            val detail = repository.loadSessionDetail(sessionId)
            if (detail != null) {
                _selectedSessionDetail.value = detail
                onLoaded()
            } else {
                showStatus("Unable to load session history.")
            }
        }
    }

    // ==================== FLASHCARD ACTIONS ====================

    fun setFlashcardFilter(filter: FlashcardFilter) {
        _selectedCardFilter.value = filter
    }

    fun startFlashcardDeck(
        category: IfrCategory? = null,
        filter: FlashcardFilter = _selectedCardFilter.value,
    ): Boolean {
        val now = System.currentTimeMillis()
        val base = if (category != null) {
            dashboardState.value.flashcards.filter { it.category == category.id }
        } else {
            dashboardState.value.flashcards
        }
        val filtered = when (filter) {
            FlashcardFilter.ALL -> base
            FlashcardFilter.DUE -> base.filter { it.dueAtMillis <= now }
            FlashcardFilter.MASTERED -> base.filter { it.repetitions >= 2 && it.intervalDays >= 3 }
            FlashcardFilter.BOOKMARKED -> base.filter { it.isBookmarked }
        }.sortedBy { it.dueAtMillis }

        if (filtered.isEmpty()) {
            showStatus("No flashcards in this view.")
            return false
        }

        _activeDeck.value = ActiveDeckState(
            title = category?.title ?: "All IFR Decks",
            categoryFilter = category?.id,
            filter = filter,
            cards = filtered,
        )
        return true
    }

    fun flipCurrentCard() {
        _activeDeck.update { state ->
            state?.copy(isFlipped = !state.isFlipped)
        }
    }

    fun rateCurrentCard(rating: CardRating) {
        val deck = _activeDeck.value ?: return
        val card = deck.currentCard ?: return
        viewModelScope.launch {
            repository.reviewFlashcard(card, rating)
        }
        val nextIndex = deck.currentIndex + 1
        val goodBoost = if (rating == CardRating.GOOD || rating == CardRating.EASY) 1 else 0
        if (nextIndex >= deck.cards.size) {
            _activeDeck.value = deck.copy(
                reviewedCount = deck.reviewedCount + 1,
                ratedGoodOrEasyCount = deck.ratedGoodOrEasyCount + goodBoost,
                isFlipped = false,
                isComplete = true,
            )
        } else {
            _activeDeck.value = deck.copy(
                currentIndex = nextIndex,
                reviewedCount = deck.reviewedCount + 1,
                ratedGoodOrEasyCount = deck.ratedGoodOrEasyCount + goodBoost,
                isFlipped = false,
            )
        }
    }

    fun previousFlashcard() {
        _activeDeck.update { state ->
            if (state == null || state.currentIndex == 0) state
            else state.copy(currentIndex = state.currentIndex - 1, isFlipped = false)
        }
    }

    fun toggleFlashcardBookmark(cardId: String) {
        val currentBookmarked = dashboardState.value.flashcards
            .firstOrNull { it.id == cardId }?.isBookmarked ?: false
        val newValue = !currentBookmarked
        viewModelScope.launch {
            repository.toggleFlashcardBookmark(cardId, newValue)
        }
        _activeDeck.update { state ->
            state?.copy(
                cards = state.cards.map { c ->
                    if (c.id == cardId) c.copy(isBookmarked = newValue) else c
                }
            )
        }
    }

    fun saveFlashcardNote(cardId: String, note: String) {
        val cleaned = note.trim()
        viewModelScope.launch {
            repository.saveFlashcardNote(cardId, cleaned)
        }
        _activeDeck.update { state ->
            state?.copy(
                cards = state.cards.map { c ->
                    if (c.id == cardId) c.copy(userNote = cleaned) else c
                },
            )
        }
    }

    fun previewCardInterval(card: FlashcardEntity, rating: CardRating): Sm2Result {
        return repository.previewSm2(card, rating)
    }

    fun closeFlashcardDeck() {
        _activeDeck.value = null
    }

    // ==================== PROCEDURE PLATE ACTIONS ====================

    fun openPlate(plate: ProcedurePlate) {
        _selectedPlate.value = plate
    }

    fun markPlateStudied(plateId: String) {
        viewModelScope.launch { repository.markPlateStudied(plateId) }
    }

    fun recordPlateTapFindScore(plateId: String, correct: Int, total: Int) {
        viewModelScope.launch { repository.recordPlateQuizScore(plateId, correct, total) }
    }

    // ==================== CHECKRIDE ACS CHECKLIST ====================

    fun toggleAcsChecklistItem(itemId: String) {
        viewModelScope.launch { preferencesManager.toggleAcsItem(itemId) }
    }

    fun resetAcsChecklist() {
        viewModelScope.launch {
            preferencesManager.resetAcsChecklist()
            showStatus("Checkride ACS checklist reset")
        }
    }

    // ==================== LOCAL BACKUP & RESTORE ====================

    suspend fun exportBackupJson(): String {
        return repository.exportBackupJson(dashboardState.value.preferences)
    }

    fun parseBackupJson(rawJson: String): Result<IfrBackupPayload> {
        return BackupSerializer.decode(rawJson)
    }

    fun applyBackup(payload: IfrBackupPayload) {
        viewModelScope.launch {
            repository.restoreBackupPayload(payload)
            preferencesManager.restorePreferences(payload.preferences)
            showStatus(
                "Backup restored: ${payload.quizSessions.size} sessions, ${payload.notesCount} notes",
            )
        }
    }

    fun reportStatusMessage(message: String) {
        showStatus(message)
    }

    // ==================== PREFERENCES & OFFLINE ACTIONS ====================

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setRotationMode(mode: RotationMode) {
        viewModelScope.launch {
            preferencesManager.setRotationMode(mode)
            val label = when (mode) {
                RotationMode.AUTO -> "Auto-rotate enabled"
                RotationMode.PORTRAIT -> "Locked to portrait"
                RotationMode.LANDSCAPE -> "Locked to landscape"
            }
            showStatus(label)
        }
    }

    fun cycleRotationMode() {
        val next = dashboardState.value.preferences.rotationMode.next()
        setRotationMode(next)
    }

    fun setStrictOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setStrictOfflineMode(enabled)
            showStatus(if (enabled) "Strict offline mode enabled" else "Standard offline cache mode enabled")
        }
    }

    fun acceptDisclaimer() {
        viewModelScope.launch {
            preferencesManager.setDisclaimerAccepted(true)
        }
    }

    fun setImmediateFeedbackDefault(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setImmediateFeedbackDefault(enabled) }
    }

    fun setTimedExamDefault(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setTimedExamDefault(enabled) }
    }

    fun setDefaultExamLength(length: Int) {
        viewModelScope.launch { preferencesManager.setDefaultExamLength(length) }
    }

    fun verifyOfflinePacks() {
        viewModelScope.launch {
            repository.verifyAllOfflinePacks()
            showStatus("All 6 study packs verified locally")
        }
    }

    fun resetQuizHistory() {
        viewModelScope.launch {
            repository.resetQuizHistory()
            showStatus("Practice test history reset")
        }
    }

    fun resetFlashcardProgress() {
        viewModelScope.launch {
            repository.resetFlashcardProgress()
            showStatus("Flashcard review intervals reset")
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun showStatus(msg: String) {
        _statusMessage.value = VerificationBanner(msg)
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val repository: IfrRepository,
        private val preferencesManager: PreferencesManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, preferencesManager) as T
        }
    }
}
