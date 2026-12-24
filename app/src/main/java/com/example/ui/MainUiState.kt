package com.example.ui

import com.example.data.local.FlashcardEntity
import com.example.data.local.PlateProgressEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizSessionEntity
import com.example.data.local.StudyActivityEntity
import com.example.data.local.StudyPackEntity
import com.example.data.preferences.UserPreferences
import com.example.data.repository.SessionDetail
import com.example.data.seed.IfrCategory
import com.example.data.seed.ProcedurePlate

enum class QuizMode(val label: String) {
    EXAM_SIM("Exam Sim"),
    CATEGORY_DRILL("Topic Drill"),
    QUICK_10("Quick 10"),
    MISSED_REVIEW("Missed Review"),
    BOOKMARKED("Bookmarked"),
}

enum class FlashcardFilter(val label: String) {
    ALL("All"),
    DUE("Due"),
    MASTERED("Mastered"),
    BOOKMARKED("Saved"),
}

enum class PlateFilter(val label: String) {
    ALL("All"),
    APPROACHES("Approaches"),
    PROCEDURES("SID / STAR"),
}

data class CategoryStats(
    val category: IfrCategory,
    val totalQuestions: Int,
    val answeredQuestions: Int,
    val correctCount: Int,
    val seenCount: Int,
    val accuracyPercent: Int,
    val totalCards: Int,
    val dueCards: Int,
    val masteredCards: Int,
) {
    val coverageFraction: Float
        get() = if (totalQuestions == 0) 0f else answeredQuestions.toFloat() / totalQuestions
}

data class AcsStatRow(
    val prefix: String,
    val title: String,
    val totalQuestions: Int,
    val seenCount: Int,
    val correctCount: Int,
    val accuracyPercent: Int,
)

data class DayActivityBar(
    val dayKey: String,
    val label: String,
    val totalActions: Int,
    val isToday: Boolean,
)

data class AppDashboardState(
    val isLoaded: Boolean = false,
    val questions: List<QuestionEntity> = emptyList(),
    val flashcards: List<FlashcardEntity> = emptyList(),
    val sessions: List<QuizSessionEntity> = emptyList(),
    val studyPacks: List<StudyPackEntity> = emptyList(),
    val recentActivity: List<StudyActivityEntity> = emptyList(),
    val plateProgress: Map<String, PlateProgressEntity> = emptyMap(),
    val platesStudiedCount: Int = 0,
    val platesPassedCount: Int = 0,
    val categoryStats: List<CategoryStats> = emptyList(),
    val acsStats: List<AcsStatRow> = emptyList(),
    val missedQuestionsCount: Int = 0,
    val bookmarkedQuestionsCount: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val overallAccuracyPercent: Int = 0,
    val readinessPercent: Int = 0,
    val bestMockScorePercent: Int? = null,
    val totalStudySeconds: Int = 0,
    val dueCardsCount: Int = 0,
    val learningCardsCount: Int = 0,
    val masteredCardsCount: Int = 0,
    val streakDays: Int = 0,
    val todayQuestionsAnswered: Int = 0,
    val todayCardsReviewed: Int = 0,
    val last7Days: List<DayActivityBar> = emptyList(),
    val recentSessionScores: List<Int> = emptyList(),
    val totalOfflineSizeKb: Int = 0,
    val preferences: UserPreferences = UserPreferences(),
)

data class ActivePlateQuizState(
    val plate: ProcedurePlate,
    val blindMode: Boolean = false,
    val currentIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val isComplete: Boolean = false,
    val finalScorePercent: Int = 0,
    val finalCorrectCount: Int = 0,
) {
    val currentQuestion get() = plate.questions.getOrNull(currentIndex)
    val answeredCount get() = answers.size
}

data class ActiveQuizState(
    val mode: QuizMode,
    val title: String,
    val categoryFilter: String,
    val questions: List<QuestionEntity>,
    val currentIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val flaggedIds: Set<String> = emptySet(),
    val immediateFeedback: Boolean = true,
    val isTimed: Boolean = false,
    val elapsedSeconds: Int = 0,
    val timeLimitSeconds: Int = 0,
    val isSubmitting: Boolean = false,
) {
    val currentQuestion: QuestionEntity?
        get() = questions.getOrNull(currentIndex)

    val answeredCount: Int
        get() = answers.size

    val isCurrentAnswered: Boolean
        get() = currentQuestion?.id?.let { answers.containsKey(it) } == true

    val remainingSeconds: Int
        get() = (timeLimitSeconds - elapsedSeconds).coerceAtLeast(0)
}

data class ActiveDeckState(
    val title: String,
    val categoryFilter: String?,
    val filter: FlashcardFilter,
    val cards: List<FlashcardEntity>,
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val reviewedCount: Int = 0,
    val ratedGoodOrEasyCount: Int = 0,
    val isComplete: Boolean = false,
) {
    val currentCard: FlashcardEntity?
        get() = cards.getOrNull(currentIndex)
}

data class VerificationBanner(
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
)

data class MainScreenState(
    val dashboard: AppDashboardState = AppDashboardState(),
    val activeQuiz: ActiveQuizState? = null,
    val activeDeck: ActiveDeckState? = null,
    val selectedSessionDetail: SessionDetail? = null,
    val selectedCardFilter: FlashcardFilter = FlashcardFilter.ALL,
    val statusMessage: VerificationBanner? = null,
)
