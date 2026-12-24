package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val category: String,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanation: String,
    val faaReference: String,
    val difficulty: Int = 1, // 1 = Standard, 2 = Challenging, 3 = Checkride Trap
    val diagramType: String = "",
    val isBookmarked: Boolean = false,
    val timesSeen: Int = 0,
    val timesCorrect: Int = 0,
    val lastAnsweredCorrect: Boolean? = null,
    val lastAnsweredAt: Long = 0L,
    val acsCode: String = "",
    val userNote: String = "",
) {
    fun options(): List<String> = listOf(optionA, optionB, optionC, optionD)
}

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey val id: String,
    val category: String,
    val front: String,
    val back: String,
    val codeBadge: String = "",
    val memoryHook: String = "",
    val diagramType: String = "",
    val isBookmarked: Boolean = false,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val dueAtMillis: Long = 0L,
    val lastReviewedAt: Long = 0L,
    val lastRating: Int = 0, // 0 = New, 1 = Again, 2 = Hard, 3 = Good, 4 = Easy
    val userNote: String = "",
)

@Entity(tableName = "quiz_sessions")
data class QuizSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mode: String, // EXAM_SIM, CATEGORY_DRILL, QUICK_10, MISSED_REVIEW, BOOKMARKED
    val title: String,
    val categoryFilter: String = "",
    val totalQuestions: Int,
    val correctCount: Int,
    val durationSeconds: Int,
    val completedAt: Long,
    val isTimed: Boolean = false,
)

@Entity(
    tableName = "quiz_answers",
    foreignKeys = [
        ForeignKey(
            entity = QuizSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId"), Index("questionId")],
)
data class QuizAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionId: Long,
    val questionId: String,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val isFlagged: Boolean = false,
)

@Entity(tableName = "study_packs")
data class StudyPackEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val versionTag: String,
    val sizeKb: Int,
    val isOfflineReady: Boolean = true,
    val lastVerifiedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_activity")
data class StudyActivityEntity(
    @PrimaryKey val dayKey: String, // yyyy-MM-dd
    val questionsAnswered: Int = 0,
    val cardsReviewed: Int = 0,
    val studySeconds: Int = 0,
)

@Entity(tableName = "plate_progress")
data class PlateProgressEntity(
    @PrimaryKey val plateId: String,
    val studiedAt: Long = 0L,
    val bestScorePercent: Int = 0,
    val lastScorePercent: Int = 0,
    val attempts: Int = 0,
    val lastCompletedAt: Long = 0L,
)
