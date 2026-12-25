package com.example.data.repository

import com.example.data.backup.BackupSerializer
import com.example.data.backup.IfrBackupPayload
import com.example.data.local.FlashcardDao
import com.example.data.local.FlashcardEntity
import com.example.data.local.PlateProgressDao
import com.example.data.local.PlateProgressEntity
import com.example.data.local.QuestionDao
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAnswerEntity
import com.example.data.local.QuizSessionDao
import com.example.data.local.QuizSessionEntity
import com.example.data.local.StudyActivityDao
import com.example.data.local.StudyActivityEntity
import com.example.data.local.StudyPackDao
import com.example.data.local.StudyPackEntity
import com.example.data.preferences.UserPreferences
import com.example.data.seed.IfrCategory
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

enum class CardRating(val value: Int, val label: String) {
    AGAIN(1, "Again"),
    HARD(2, "Hard"),
    GOOD(3, "Good"),
    EASY(4, "Easy"),
}

data class Sm2Result(
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Double,
    val nextDueAtMillis: Long,
    val displayLabel: String,
)

data class QuizSubmissionAnswer(
    val questionId: String,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val isFlagged: Boolean,
)

data class SessionDetail(
    val session: QuizSessionEntity,
    val items: List<SessionReviewItem>,
)

data class SessionReviewItem(
    val question: QuestionEntity,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val isFlagged: Boolean,
)

class IfrRepository(
    private val questionDao: QuestionDao,
    private val flashcardDao: FlashcardDao,
    private val quizSessionDao: QuizSessionDao,
    private val studyPackDao: StudyPackDao,
    private val studyActivityDao: StudyActivityDao,
    private val plateProgressDao: PlateProgressDao,
) {
    val allQuestions: Flow<List<QuestionEntity>> = questionDao.observeAllQuestions()
    val missedQuestions: Flow<List<QuestionEntity>> = questionDao.observeMissedQuestions()
    val bookmarkedQuestions: Flow<List<QuestionEntity>> = questionDao.observeBookmarkedQuestions()
    val allFlashcards: Flow<List<FlashcardEntity>> = flashcardDao.observeAllFlashcards()
    val allSessions: Flow<List<QuizSessionEntity>> = quizSessionDao.observeAllSessions()
    val allStudyPacks: Flow<List<StudyPackEntity>> = studyPackDao.observeAllPacks()
    val recentActivity: Flow<List<StudyActivityEntity>> = studyActivityDao.observeRecentActivity()
    val allPlateProgress: Flow<List<PlateProgressEntity>> = plateProgressDao.observeAll()

    fun previewSm2(card: FlashcardEntity, rating: CardRating, nowMillis: Long = System.currentTimeMillis()): Sm2Result {
        var reps = card.repetitions
        var intervalDays = card.intervalDays
        var ease = card.easeFactor

        when (rating) {
            CardRating.AGAIN -> {
                reps = 0
                intervalDays = 0
                ease = max(1.3, ease - 0.2)
                return Sm2Result(
                    repetitions = reps,
                    intervalDays = intervalDays,
                    easeFactor = ease,
                    nextDueAtMillis = nowMillis + 60_000L * 10L, // 10 min
                    displayLabel = "10m",
                )
            }
            CardRating.HARD -> {
                ease = max(1.3, ease - 0.15)
                if (reps == 0) {
                    reps = 1
                    intervalDays = 1
                    return Sm2Result(reps, intervalDays, ease, nowMillis + DAY_MS / 2, "12h")
                } else {
                    intervalDays = max(1, (intervalDays * 1.2).roundToInt())
                    reps += 1
                    return Sm2Result(reps, intervalDays, ease, nowMillis + intervalDays * DAY_MS, "${intervalDays}d")
                }
            }
            CardRating.GOOD -> {
                intervalDays = when (reps) {
                    0 -> 1
                    1 -> 3
                    else -> max(4, (intervalDays * ease).roundToInt())
                }
                reps += 1
                return Sm2Result(reps, intervalDays, ease, nowMillis + intervalDays * DAY_MS, "${intervalDays}d")
            }
            CardRating.EASY -> {
                ease += 0.15
                intervalDays = when (reps) {
                    0 -> 4
                    1 -> 7
                    else -> max(7, (intervalDays * ease * 1.3).roundToInt())
                }
                reps += 1
                return Sm2Result(reps, intervalDays, ease, nowMillis + intervalDays * DAY_MS, "${intervalDays}d")
            }
        }
    }

    suspend fun reviewFlashcard(card: FlashcardEntity, rating: CardRating) {
        val now = System.currentTimeMillis()
        val result = previewSm2(card, rating, now)
        flashcardDao.update(
            card.copy(
                repetitions = result.repetitions,
                intervalDays = result.intervalDays,
                easeFactor = result.easeFactor,
                dueAtMillis = result.nextDueAtMillis,
                lastReviewedAt = now,
                lastRating = rating.value,
            )
        )
        recordActivity(questionsDelta = 0, cardsDelta = 1, secondsDelta = 15)
    }

    suspend fun toggleQuestionBookmark(questionId: String, bookmarked: Boolean) {
        questionDao.setBookmarked(questionId, bookmarked)
    }

    suspend fun toggleFlashcardBookmark(cardId: String, bookmarked: Boolean) {
        flashcardDao.setBookmarked(cardId, bookmarked)
    }

    suspend fun saveQuestionNote(questionId: String, note: String) {
        questionDao.setUserNote(questionId, note.trim())
    }

    suspend fun saveFlashcardNote(cardId: String, note: String) {
        flashcardDao.setUserNote(cardId, note.trim())
    }

    suspend fun recordSingleQuestionAnswer(questionId: String, isCorrect: Boolean) {
        questionDao.recordAnswer(questionId, isCorrect, System.currentTimeMillis())
        recordActivity(questionsDelta = 1, cardsDelta = 0, secondsDelta = 30)
    }

    suspend fun saveCompletedSession(
        mode: String,
        title: String,
        categoryFilter: String,
        durationSeconds: Int,
        isTimed: Boolean,
        answers: List<QuizSubmissionAnswer>,
        alreadyRecordedIndividually: Boolean,
    ): Long {
        val now = System.currentTimeMillis()
        val correctCount = answers.count { it.isCorrect }
        val sessionId = quizSessionDao.insertSession(
            QuizSessionEntity(
                mode = mode,
                title = title,
                categoryFilter = categoryFilter,
                totalQuestions = answers.size,
                correctCount = correctCount,
                durationSeconds = durationSeconds,
                completedAt = now,
                isTimed = isTimed,
            )
        )
        quizSessionDao.insertAnswers(
            answers.map { ans ->
                QuizAnswerEntity(
                    sessionId = sessionId,
                    questionId = ans.questionId,
                    selectedIndex = ans.selectedIndex,
                    isCorrect = ans.isCorrect,
                    isFlagged = ans.isFlagged,
                )
            }
        )
        if (!alreadyRecordedIndividually) {
            answers.forEach { ans ->
                questionDao.recordAnswer(ans.questionId, ans.isCorrect, now)
            }
            recordActivity(
                questionsDelta = answers.size,
                cardsDelta = 0,
                secondsDelta = durationSeconds.coerceAtLeast(15),
            )
        }
        return sessionId
    }

    suspend fun loadSessionDetail(sessionId: Long): SessionDetail? {
        val session = quizSessionDao.getSessionById(sessionId) ?: return null
        val answers = quizSessionDao.getAnswersForSession(sessionId)
        val questionsMap = questionDao.getAllSnapshot().associateBy { it.id }
        val items = answers.mapNotNull { ans ->
            val q = questionsMap[ans.questionId] ?: return@mapNotNull null
            SessionReviewItem(
                question = q,
                selectedIndex = ans.selectedIndex,
                isCorrect = ans.isCorrect,
                isFlagged = ans.isFlagged,
            )
        }
        return SessionDetail(session, items)
    }

    suspend fun verifyAllOfflinePacks() {
        studyPackDao.markAllVerified(System.currentTimeMillis())
    }

    suspend fun markPlateStudied(plateId: String) {
        val now = System.currentTimeMillis()
        val existing = plateProgressDao.getById(plateId)
        val updated = existing?.copy(studiedAt = now) ?: PlateProgressEntity(
            plateId = plateId,
            studiedAt = now,
        )
        plateProgressDao.upsert(updated)
    }

    suspend fun recordPlateQuizScore(plateId: String, correctCount: Int, totalCount: Int) {
        val now = System.currentTimeMillis()
        val pct = if (totalCount > 0) ((correctCount.toFloat() / totalCount) * 100f).roundToInt() else 0
        val existing = plateProgressDao.getById(plateId)
        val updated = if (existing == null) {
            PlateProgressEntity(
                plateId = plateId,
                studiedAt = now,
                bestScorePercent = pct,
                lastScorePercent = pct,
                attempts = 1,
                lastCompletedAt = now,
            )
        } else {
            existing.copy(
                studiedAt = if (existing.studiedAt == 0L) now else existing.studiedAt,
                bestScorePercent = max(existing.bestScorePercent, pct),
                lastScorePercent = pct,
                attempts = existing.attempts + 1,
                lastCompletedAt = now,
            )
        }
        plateProgressDao.upsert(updated)
        recordActivity(questionsDelta = totalCount, cardsDelta = 0, secondsDelta = totalCount * 25)
    }

    suspend fun resetQuizHistory() {
        quizSessionDao.clearAllSessions()
        questionDao.resetAllStats()
        studyActivityDao.clearAll()
        plateProgressDao.clearAll()
    }

    suspend fun resetFlashcardProgress() {
        flashcardDao.resetAllProgress()
    }

    suspend fun resetCategoryProgress(category: IfrCategory) {
        questionDao.resetCategoryStats(category.id)
        flashcardDao.resetCategoryProgress(category.id)
    }

    suspend fun exportBackupJson(preferences: UserPreferences): String {
        val questions = questionDao.getAllSnapshot()
        val flashcards = flashcardDao.getAllSnapshot()
        val sessions = quizSessionDao.getAllSessionsSnapshot().map { session ->
            session to quizSessionDao.getAnswersForSession(session.id)
        }
        val activity = studyActivityDao.getAllSnapshot()
        val plates = plateProgressDao.getAllSnapshot()
        return BackupSerializer.encode(
            preferences = preferences,
            questions = questions,
            flashcards = flashcards,
            sessionsWithAnswers = sessions,
            studyActivity = activity,
            plateProgress = plates,
        )
    }

    suspend fun restoreBackupPayload(payload: IfrBackupPayload) {
        questionDao.clearAllUserState()
        payload.questionStats.forEach { q ->
            questionDao.restoreStats(
                id = q.id,
                isBookmarked = q.isBookmarked,
                timesSeen = q.timesSeen,
                timesCorrect = q.timesCorrect,
                lastAnsweredCorrect = q.lastAnsweredCorrect,
                lastAnsweredAt = q.lastAnsweredAt,
                userNote = q.userNote,
            )
        }

        flashcardDao.clearAllUserState()
        payload.flashcardStats.forEach { c ->
            flashcardDao.restoreStats(
                id = c.id,
                isBookmarked = c.isBookmarked,
                repetitions = c.repetitions,
                intervalDays = c.intervalDays,
                easeFactor = c.easeFactor,
                dueAtMillis = c.dueAtMillis,
                lastReviewedAt = c.lastReviewedAt,
                lastRating = c.lastRating,
                userNote = c.userNote,
            )
        }

        quizSessionDao.clearAllSessions()
        payload.quizSessions.forEach { s ->
            val sessionId = quizSessionDao.insertSession(
                QuizSessionEntity(
                    mode = s.mode,
                    title = s.title,
                    categoryFilter = s.categoryFilter,
                    totalQuestions = s.totalQuestions,
                    correctCount = s.correctCount,
                    durationSeconds = s.durationSeconds,
                    completedAt = s.completedAt,
                    isTimed = s.isTimed,
                ),
            )
            if (s.answers.isNotEmpty()) {
                quizSessionDao.insertAnswers(
                    s.answers.map { a ->
                        QuizAnswerEntity(
                            sessionId = sessionId,
                            questionId = a.questionId,
                            selectedIndex = a.selectedIndex,
                            isCorrect = a.isCorrect,
                            isFlagged = a.isFlagged,
                        )
                    },
                )
            }
        }

        studyActivityDao.clearAll()
        payload.studyActivity.forEach { studyActivityDao.upsert(it) }

        plateProgressDao.clearAll()
        payload.plateProgress.forEach { plateProgressDao.upsert(it) }
    }

    private suspend fun recordActivity(questionsDelta: Int, cardsDelta: Int, secondsDelta: Int) {
        val key = todayKey()
        val existing = studyActivityDao.getDay(key)
        val updated = if (existing == null) {
            StudyActivityEntity(
                dayKey = key,
                questionsAnswered = questionsDelta,
                cardsReviewed = cardsDelta,
                studySeconds = secondsDelta,
            )
        } else {
            existing.copy(
                questionsAnswered = existing.questionsAnswered + questionsDelta,
                cardsReviewed = existing.cardsReviewed + cardsDelta,
                studySeconds = existing.studySeconds + secondsDelta,
            )
        }
        studyActivityDao.upsert(updated)
    }

    companion object {
        private const val DAY_MS = 24L * 60L * 60L * 1000L

        fun todayKey(offsetDays: Int = 0): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offsetDays)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return sdf.format(cal.time)
        }

        fun formatShortDay(dayKey: String): String {
            return runCatching {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val date: Date = parser.parse(dayKey) ?: return dayKey.takeLast(2)
                SimpleDateFormat("EEE", Locale.US).format(date)
            }.getOrDefault(dayKey.takeLast(2))
        }

        fun computeStreak(activity: List<StudyActivityEntity>): Int {
            val activeDays = activity
                .filter { it.questionsAnswered > 0 || it.cardsReviewed > 0 }
                .map { it.dayKey }
                .toSet()
            var streak = 0
            // Allow streak to continue if today has no activity yet but yesterday did
            var offset = if (activeDays.contains(todayKey(0))) 0 else -1
            while (activeDays.contains(todayKey(offset))) {
                streak += 1
                offset -= 1
            }
            return streak
        }
    }
}
