package com.example.data.backup

import com.example.data.local.FlashcardEntity
import com.example.data.local.PlateProgressEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAnswerEntity
import com.example.data.local.QuizSessionEntity
import com.example.data.local.StudyActivityEntity
import com.example.data.preferences.RotationMode
import com.example.data.preferences.UserPreferences
import com.example.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

data class BackupQuestionStat(
    val id: String,
    val isBookmarked: Boolean,
    val timesSeen: Int,
    val timesCorrect: Int,
    val lastAnsweredCorrect: Boolean?,
    val lastAnsweredAt: Long,
    val userNote: String,
)

data class BackupFlashcardStat(
    val id: String,
    val isBookmarked: Boolean,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Double,
    val dueAtMillis: Long,
    val lastReviewedAt: Long,
    val lastRating: Int,
    val userNote: String,
)

data class BackupQuizAnswer(
    val questionId: String,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val isFlagged: Boolean,
)

data class BackupQuizSession(
    val mode: String,
    val title: String,
    val categoryFilter: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val durationSeconds: Int,
    val completedAt: Long,
    val isTimed: Boolean,
    val answers: List<BackupQuizAnswer>,
)

data class IfrBackupPayload(
    val schemaVersion: Int,
    val exportedAt: Long,
    val preferences: UserPreferences,
    val questionStats: List<BackupQuestionStat>,
    val flashcardStats: List<BackupFlashcardStat>,
    val quizSessions: List<BackupQuizSession>,
    val studyActivity: List<StudyActivityEntity>,
    val plateProgress: List<PlateProgressEntity>,
) {
    val notesCount: Int
        get() = questionStats.count { it.userNote.isNotBlank() } +
            flashcardStats.count { it.userNote.isNotBlank() }
}

object BackupSerializer {
    private const val APP_ID = "IFR Deck"
    private const val SCHEMA_VERSION = 1

    fun encode(
        preferences: UserPreferences,
        questions: List<QuestionEntity>,
        flashcards: List<FlashcardEntity>,
        sessionsWithAnswers: List<Pair<QuizSessionEntity, List<QuizAnswerEntity>>>,
        studyActivity: List<StudyActivityEntity>,
        plateProgress: List<PlateProgressEntity>,
        exportedAt: Long = System.currentTimeMillis(),
    ): String {
        val root = JSONObject()
        root.put("app", APP_ID)
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAt", exportedAt)

        val prefsObj = JSONObject().apply {
            put("themeMode", preferences.themeMode.name)
            put("rotationMode", preferences.rotationMode.name)
            put("strictOfflineMode", preferences.strictOfflineMode)
            put("immediateFeedbackDefault", preferences.immediateFeedbackDefault)
            put("timedExamDefault", preferences.timedExamDefault)
            put("defaultExamLength", preferences.defaultExamLength)
            put("dailyGoalQuestions", preferences.dailyGoalQuestions)
            put("checkedAcsIds", JSONArray(preferences.checkedAcsIds.sorted()))
        }
        root.put("preferences", prefsObj)

        val qArr = JSONArray()
        questions.filter { it.timesSeen > 0 || it.isBookmarked || it.userNote.isNotBlank() }.forEach { q ->
            qArr.put(
                JSONObject().apply {
                    put("id", q.id)
                    put("isBookmarked", q.isBookmarked)
                    put("timesSeen", q.timesSeen)
                    put("timesCorrect", q.timesCorrect)
                    if (q.lastAnsweredCorrect != null) {
                        put("lastAnsweredCorrect", q.lastAnsweredCorrect)
                    } else {
                        put("lastAnsweredCorrect", JSONObject.NULL)
                    }
                    put("lastAnsweredAt", q.lastAnsweredAt)
                    put("userNote", q.userNote)
                },
            )
        }
        root.put("questionStats", qArr)

        val fArr = JSONArray()
        flashcards.filter {
            it.repetitions > 0 || it.lastReviewedAt > 0L || it.isBookmarked || it.userNote.isNotBlank()
        }.forEach { c ->
            fArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("isBookmarked", c.isBookmarked)
                    put("repetitions", c.repetitions)
                    put("intervalDays", c.intervalDays)
                    put("easeFactor", c.easeFactor)
                    put("dueAtMillis", c.dueAtMillis)
                    put("lastReviewedAt", c.lastReviewedAt)
                    put("lastRating", c.lastRating)
                    put("userNote", c.userNote)
                },
            )
        }
        root.put("flashcardStats", fArr)

        val sArr = JSONArray()
        sessionsWithAnswers.forEach { (session, answers) ->
            val ansArr = JSONArray()
            answers.forEach { a ->
                ansArr.put(
                    JSONObject().apply {
                        put("questionId", a.questionId)
                        put("selectedIndex", a.selectedIndex)
                        put("isCorrect", a.isCorrect)
                        put("isFlagged", a.isFlagged)
                    },
                )
            }
            sArr.put(
                JSONObject().apply {
                    put("mode", session.mode)
                    put("title", session.title)
                    put("categoryFilter", session.categoryFilter)
                    put("totalQuestions", session.totalQuestions)
                    put("correctCount", session.correctCount)
                    put("durationSeconds", session.durationSeconds)
                    put("completedAt", session.completedAt)
                    put("isTimed", session.isTimed)
                    put("answers", ansArr)
                },
            )
        }
        root.put("quizSessions", sArr)

        val actArr = JSONArray()
        studyActivity.forEach { d ->
            actArr.put(
                JSONObject().apply {
                    put("dayKey", d.dayKey)
                    put("questionsAnswered", d.questionsAnswered)
                    put("cardsReviewed", d.cardsReviewed)
                    put("studySeconds", d.studySeconds)
                },
            )
        }
        root.put("studyActivity", actArr)

        val pArr = JSONArray()
        plateProgress.forEach { p ->
            pArr.put(
                JSONObject().apply {
                    put("plateId", p.plateId)
                    put("studiedAt", p.studiedAt)
                    put("bestScorePercent", p.bestScorePercent)
                    put("lastScorePercent", p.lastScorePercent)
                    put("attempts", p.attempts)
                    put("lastCompletedAt", p.lastCompletedAt)
                },
            )
        }
        root.put("plateProgress", pArr)

        return root.toString(2)
    }

    fun decode(rawJson: String): Result<IfrBackupPayload> = runCatching {
        val root = JSONObject(rawJson)
        val app = root.optString("app")
        require(app == APP_ID) { "Not an IFR Deck backup file." }
        val version = root.optInt("schemaVersion", 0)
        require(version >= 1) { "Unsupported backup format version." }

        val prefsObj = root.optJSONObject("preferences") ?: JSONObject()
        val themeStr = prefsObj.optString("themeMode", ThemeMode.DARK.name)
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.DARK
        val rotStr = prefsObj.optString("rotationMode", RotationMode.AUTO.name)
        val rotationMode = RotationMode.entries.firstOrNull { it.name == rotStr } ?: RotationMode.AUTO
        val acsIds = mutableSetOf<String>()
        val acsArr = prefsObj.optJSONArray("checkedAcsIds")
        if (acsArr != null) {
            for (i in 0 until acsArr.length()) {
                val id = acsArr.optString(i)
                if (id.isNotBlank()) acsIds.add(id)
            }
        }
        val prefs = UserPreferences(
            themeMode = themeMode,
            rotationMode = rotationMode,
            strictOfflineMode = prefsObj.optBoolean("strictOfflineMode", true),
            immediateFeedbackDefault = prefsObj.optBoolean("immediateFeedbackDefault", true),
            timedExamDefault = prefsObj.optBoolean("timedExamDefault", true),
            defaultExamLength = prefsObj.optInt("defaultExamLength", 20).coerceIn(5, 60),
            dailyGoalQuestions = prefsObj.optInt("dailyGoalQuestions", 20).coerceIn(5, 100),
            checkedAcsIds = acsIds,
        )

        val qStats = mutableListOf<BackupQuestionStat>()
        val qArr = root.optJSONArray("questionStats") ?: JSONArray()
        for (i in 0 until qArr.length()) {
            val o = qArr.getJSONObject(i)
            val id = o.optString("id")
            if (id.isBlank()) continue
            val lastCorrect: Boolean? = if (o.isNull("lastAnsweredCorrect")) null else o.optBoolean("lastAnsweredCorrect")
            qStats.add(
                BackupQuestionStat(
                    id = id,
                    isBookmarked = o.optBoolean("isBookmarked", false),
                    timesSeen = o.optInt("timesSeen", 0).coerceAtLeast(0),
                    timesCorrect = o.optInt("timesCorrect", 0).coerceAtLeast(0),
                    lastAnsweredCorrect = lastCorrect,
                    lastAnsweredAt = o.optLong("lastAnsweredAt", 0L),
                    userNote = o.optString("userNote", ""),
                ),
            )
        }

        val fStats = mutableListOf<BackupFlashcardStat>()
        val fArr = root.optJSONArray("flashcardStats") ?: JSONArray()
        for (i in 0 until fArr.length()) {
            val o = fArr.getJSONObject(i)
            val id = o.optString("id")
            if (id.isBlank()) continue
            fStats.add(
                BackupFlashcardStat(
                    id = id,
                    isBookmarked = o.optBoolean("isBookmarked", false),
                    repetitions = o.optInt("repetitions", 0).coerceAtLeast(0),
                    intervalDays = o.optInt("intervalDays", 0).coerceAtLeast(0),
                    easeFactor = o.optDouble("easeFactor", 2.5).coerceAtLeast(1.3),
                    dueAtMillis = o.optLong("dueAtMillis", 0L),
                    lastReviewedAt = o.optLong("lastReviewedAt", 0L),
                    lastRating = o.optInt("lastRating", 0).coerceIn(0, 4),
                    userNote = o.optString("userNote", ""),
                ),
            )
        }

        val sessions = mutableListOf<BackupQuizSession>()
        val sArr = root.optJSONArray("quizSessions") ?: JSONArray()
        for (i in 0 until sArr.length()) {
            val o = sArr.getJSONObject(i)
            val answers = mutableListOf<BackupQuizAnswer>()
            val ansArr = o.optJSONArray("answers") ?: JSONArray()
            for (j in 0 until ansArr.length()) {
                val a = ansArr.getJSONObject(j)
                val qid = a.optString("questionId")
                if (qid.isBlank()) continue
                answers.add(
                    BackupQuizAnswer(
                        questionId = qid,
                        selectedIndex = a.optInt("selectedIndex", -1),
                        isCorrect = a.optBoolean("isCorrect", false),
                        isFlagged = a.optBoolean("isFlagged", false),
                    ),
                )
            }
            sessions.add(
                BackupQuizSession(
                    mode = o.optString("mode", "QUICK_10"),
                    title = o.optString("title", "Practice Session"),
                    categoryFilter = o.optString("categoryFilter", ""),
                    totalQuestions = o.optInt("totalQuestions", answers.size),
                    correctCount = o.optInt("correctCount", answers.count { it.isCorrect }),
                    durationSeconds = o.optInt("durationSeconds", 0),
                    completedAt = o.optLong("completedAt", 0L),
                    isTimed = o.optBoolean("isTimed", false),
                    answers = answers,
                ),
            )
        }

        val activity = mutableListOf<StudyActivityEntity>()
        val actArr = root.optJSONArray("studyActivity") ?: JSONArray()
        for (i in 0 until actArr.length()) {
            val o = actArr.getJSONObject(i)
            val dayKey = o.optString("dayKey")
            if (dayKey.isBlank()) continue
            activity.add(
                StudyActivityEntity(
                    dayKey = dayKey,
                    questionsAnswered = o.optInt("questionsAnswered", 0).coerceAtLeast(0),
                    cardsReviewed = o.optInt("cardsReviewed", 0).coerceAtLeast(0),
                    studySeconds = o.optInt("studySeconds", 0).coerceAtLeast(0),
                ),
            )
        }

        val plates = mutableListOf<PlateProgressEntity>()
        val pArr = root.optJSONArray("plateProgress") ?: JSONArray()
        for (i in 0 until pArr.length()) {
            val o = pArr.getJSONObject(i)
            val pid = o.optString("plateId")
            if (pid.isBlank()) continue
            plates.add(
                PlateProgressEntity(
                    plateId = pid,
                    studiedAt = o.optLong("studiedAt", 0L),
                    bestScorePercent = o.optInt("bestScorePercent", 0).coerceIn(0, 100),
                    lastScorePercent = o.optInt("lastScorePercent", 0).coerceIn(0, 100),
                    attempts = o.optInt("attempts", 0).coerceAtLeast(0),
                    lastCompletedAt = o.optLong("lastCompletedAt", 0L),
                ),
            )
        }

        IfrBackupPayload(
            schemaVersion = version,
            exportedAt = root.optLong("exportedAt", 0L),
            preferences = prefs,
            questionStats = qStats,
            flashcardStats = fStats,
            quizSessions = sessions,
            studyActivity = activity,
            plateProgress = plates,
        )
    }
}
