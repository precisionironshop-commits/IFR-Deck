package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY category, id")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE category = :category ORDER BY id")
    fun observeByCategory(category: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE lastAnsweredCorrect = 0 ORDER BY lastAnsweredAt DESC")
    fun observeMissedQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY id")
    fun observeBookmarkedQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun count(): Int

    @Query("SELECT * FROM questions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): QuestionEntity?

    @Query("SELECT * FROM questions")
    suspend fun getAllSnapshot(): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<QuestionEntity>)

    @Query(
        """
        UPDATE questions
        SET prompt = :prompt,
            optionA = :optionA,
            optionB = :optionB,
            optionC = :optionC,
            optionD = :optionD,
            correctIndex = :correctIndex,
            explanation = :explanation,
            faaReference = :faaReference,
            difficulty = :difficulty,
            diagramType = :diagramType,
            acsCode = :acsCode
        WHERE id = :id
        """
    )
    suspend fun updateContent(
        id: String,
        prompt: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String,
        faaReference: String,
        difficulty: Int,
        diagramType: String?,
        acsCode: String,
    )

    @Query("UPDATE questions SET userNote = :note WHERE id = :questionId")
    suspend fun setUserNote(questionId: String, note: String)

    @Query(
        """
        UPDATE questions 
        SET timesSeen = timesSeen + 1,
            timesCorrect = timesCorrect + CASE WHEN :isCorrect THEN 1 ELSE 0 END,
            lastAnsweredCorrect = :isCorrect,
            lastAnsweredAt = :timestamp
        WHERE id = :questionId
        """
    )
    suspend fun recordAnswer(questionId: String, isCorrect: Boolean, timestamp: Long)

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :questionId")
    suspend fun setBookmarked(questionId: String, bookmarked: Boolean)

    @Query(
        """
        UPDATE questions 
        SET timesSeen = 0, timesCorrect = 0, lastAnsweredCorrect = NULL, lastAnsweredAt = 0
        """
    )
    suspend fun resetAllStats()

    @Query(
        """
        UPDATE questions 
        SET timesSeen = 0, timesCorrect = 0, lastAnsweredCorrect = NULL, lastAnsweredAt = 0
        WHERE category = :category
        """
    )
    suspend fun resetCategoryStats(category: String)

    @Query(
        """
        UPDATE questions
        SET isBookmarked = 0, timesSeen = 0, timesCorrect = 0, lastAnsweredCorrect = NULL, lastAnsweredAt = 0, userNote = ''
        """
    )
    suspend fun clearAllUserState()

    @Query(
        """
        UPDATE questions
        SET isBookmarked = :isBookmarked,
            timesSeen = :timesSeen,
            timesCorrect = :timesCorrect,
            lastAnsweredCorrect = :lastAnsweredCorrect,
            lastAnsweredAt = :lastAnsweredAt,
            userNote = :userNote
        WHERE id = :id
        """
    )
    suspend fun restoreStats(
        id: String,
        isBookmarked: Boolean,
        timesSeen: Int,
        timesCorrect: Int,
        lastAnsweredCorrect: Boolean?,
        lastAnsweredAt: Long,
        userNote: String,
    )
}

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards ORDER BY category, id")
    fun observeAllFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE category = :category ORDER BY id")
    fun observeByCategory(category: String): Flow<List<FlashcardEntity>>

    @Query("SELECT COUNT(*) FROM flashcards")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<FlashcardEntity>)

    @Query(
        """
        UPDATE flashcards
        SET front = :front,
            back = :back,
            codeBadge = :codeBadge,
            memoryHook = :memoryHook,
            diagramType = :diagramType
        WHERE id = :id
        """
    )
    suspend fun updateContent(
        id: String,
        front: String,
        back: String,
        codeBadge: String,
        memoryHook: String,
        diagramType: String?,
    )

    @Update
    suspend fun update(card: FlashcardEntity)

    @Query("UPDATE flashcards SET isBookmarked = :bookmarked WHERE id = :cardId")
    suspend fun setBookmarked(cardId: String, bookmarked: Boolean)

    @Query("UPDATE flashcards SET userNote = :note WHERE id = :cardId")
    suspend fun setUserNote(cardId: String, note: String)

    @Query(
        """
        UPDATE flashcards 
        SET repetitions = 0, intervalDays = 0, easeFactor = 2.5, dueAtMillis = 0, lastReviewedAt = 0, lastRating = 0
        """
    )
    suspend fun resetAllProgress()

    @Query(
        """
        UPDATE flashcards 
        SET repetitions = 0, intervalDays = 0, easeFactor = 2.5, dueAtMillis = 0, lastReviewedAt = 0, lastRating = 0
        WHERE category = :category
        """
    )
    suspend fun resetCategoryProgress(category: String)

    @Query("SELECT * FROM flashcards")
    suspend fun getAllSnapshot(): List<FlashcardEntity>

    @Query(
        """
        UPDATE flashcards
        SET isBookmarked = 0, repetitions = 0, intervalDays = 0, easeFactor = 2.5, dueAtMillis = 0, lastReviewedAt = 0, lastRating = 0, userNote = ''
        """
    )
    suspend fun clearAllUserState()

    @Query(
        """
        UPDATE flashcards
        SET isBookmarked = :isBookmarked,
            repetitions = :repetitions,
            intervalDays = :intervalDays,
            easeFactor = :easeFactor,
            dueAtMillis = :dueAtMillis,
            lastReviewedAt = :lastReviewedAt,
            lastRating = :lastRating,
            userNote = :userNote
        WHERE id = :id
        """
    )
    suspend fun restoreStats(
        id: String,
        isBookmarked: Boolean,
        repetitions: Int,
        intervalDays: Int,
        easeFactor: Double,
        dueAtMillis: Long,
        lastReviewedAt: Long,
        lastRating: Int,
        userNote: String,
    )
}

@Dao
interface QuizSessionDao {
    @Query("SELECT * FROM quiz_sessions ORDER BY completedAt DESC")
    fun observeAllSessions(): Flow<List<QuizSessionEntity>>

    @Query("SELECT * FROM quiz_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: Long): QuizSessionEntity?

    @Query("SELECT * FROM quiz_answers WHERE sessionId = :sessionId ORDER BY id")
    suspend fun getAnswersForSession(sessionId: Long): List<QuizAnswerEntity>

    @Insert
    suspend fun insertSession(session: QuizSessionEntity): Long

    @Insert
    suspend fun insertAnswers(answers: List<QuizAnswerEntity>)

    @Query("DELETE FROM quiz_sessions")
    suspend fun clearAllSessions()

    @Query("SELECT * FROM quiz_sessions ORDER BY completedAt DESC")
    suspend fun getAllSessionsSnapshot(): List<QuizSessionEntity>
}

@Dao
interface StudyPackDao {
    @Query("SELECT * FROM study_packs ORDER BY id")
    fun observeAllPacks(): Flow<List<StudyPackEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(packs: List<StudyPackEntity>)

    @Query("UPDATE study_packs SET versionTag = :versionTag WHERE versionTag != :versionTag")
    suspend fun updateAllVersionTags(versionTag: String)

    @Query("UPDATE study_packs SET lastVerifiedAt = :timestamp, isOfflineReady = 1")
    suspend fun markAllVerified(timestamp: Long)

    @Query("UPDATE study_packs SET lastVerifiedAt = :timestamp, isOfflineReady = 1 WHERE id = :packId")
    suspend fun markVerified(packId: String, timestamp: Long)
}

@Dao
interface StudyActivityDao {
    @Query("SELECT * FROM study_activity ORDER BY dayKey DESC LIMIT 30")
    fun observeRecentActivity(): Flow<List<StudyActivityEntity>>

    @Query("SELECT * FROM study_activity WHERE dayKey = :dayKey LIMIT 1")
    suspend fun getDay(dayKey: String): StudyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(activity: StudyActivityEntity)

    @Query("DELETE FROM study_activity")
    suspend fun clearAll()

    @Query("SELECT * FROM study_activity")
    suspend fun getAllSnapshot(): List<StudyActivityEntity>
}

@Dao
interface PlateProgressDao {
    @Query("SELECT * FROM plate_progress")
    fun observeAll(): Flow<List<PlateProgressEntity>>

    @Query("SELECT * FROM plate_progress WHERE plateId = :plateId LIMIT 1")
    suspend fun getById(plateId: String): PlateProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: PlateProgressEntity)

    @Query("DELETE FROM plate_progress")
    suspend fun clearAll()

    @Query("SELECT * FROM plate_progress")
    suspend fun getAllSnapshot(): List<PlateProgressEntity>
}
