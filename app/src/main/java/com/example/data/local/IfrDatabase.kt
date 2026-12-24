package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.seed.FlashcardBankSeed
import com.example.data.seed.IfrCategory
import com.example.data.seed.QuestionBankCoreSeed
import com.example.data.seed.QuestionBankOpsSeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        QuestionEntity::class,
        FlashcardEntity::class,
        QuizSessionEntity::class,
        QuizAnswerEntity::class,
        StudyPackEntity::class,
        StudyActivityEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class IfrDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun quizSessionDao(): QuizSessionDao
    abstract fun studyPackDao(): StudyPackDao
    abstract fun studyActivityDao(): StudyActivityDao

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val questions = QuestionBankCoreSeed.build() + QuestionBankOpsSeed.build()
        questionDao().insertAllIgnore(questions)

        val flashcards = FlashcardBankSeed.build()
        flashcardDao().insertAllIgnore(flashcards)

        val now = System.currentTimeMillis()
        val packs = IfrCategory.entries.map { cat ->
            StudyPackEntity(
                id = "pack_${cat.id}",
                category = cat.id,
                title = cat.title,
                subtitle = cat.subtitle,
                versionTag = cat.versionTag,
                sizeKb = cat.sizeKb,
                isOfflineReady = true,
                lastVerifiedAt = now,
            )
        }
        studyPackDao().insertAllIgnore(packs)
    }

    companion object {
        @Volatile
        private var INSTANCE: IfrDatabase? = null

        fun getInstance(context: Context): IfrDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IfrDatabase::class.java,
                    "ifr_deck_offline.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
