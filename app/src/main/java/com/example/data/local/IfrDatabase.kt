package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.seed.AcsCodes
import com.example.data.seed.FlashcardBankExtraSeed
import com.example.data.seed.FlashcardBankSeed
import com.example.data.seed.IfrCategory
import com.example.data.seed.QuestionBankAdvCoreSeed
import com.example.data.seed.QuestionBankAdvOpsSeed
import com.example.data.seed.QuestionBankBonusSeed
import com.example.data.seed.QuestionBankCoreSeed
import com.example.data.seed.QuestionBankExamCoreSeed
import com.example.data.seed.QuestionBankExamOpsSeed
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
        PlateProgressEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class IfrDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun quizSessionDao(): QuizSessionDao
    abstract fun studyPackDao(): StudyPackDao
    abstract fun studyActivityDao(): StudyActivityDao
    abstract fun plateProgressDao(): PlateProgressDao

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val qDao = questionDao()
        val questions = (
            QuestionBankCoreSeed.build() +
                QuestionBankOpsSeed.build() +
                QuestionBankAdvCoreSeed.build() +
                QuestionBankAdvOpsSeed.build() +
                QuestionBankExamCoreSeed.build() +
                QuestionBankExamOpsSeed.build() +
                QuestionBankBonusSeed.build()
            ).map { q ->
            q.copy(acsCode = AcsCodes.forQuestion(q.id, q.acsCode))
        }
        qDao.insertAllIgnore(questions)
        questions.forEach { q ->
            qDao.updateContent(
                id = q.id,
                prompt = q.prompt,
                optionA = q.optionA,
                optionB = q.optionB,
                optionC = q.optionC,
                optionD = q.optionD,
                correctIndex = q.correctIndex,
                explanation = q.explanation,
                faaReference = q.faaReference,
                difficulty = q.difficulty,
                diagramType = q.diagramType,
                acsCode = q.acsCode,
            )
        }

        val fDao = flashcardDao()
        val flashcards = FlashcardBankSeed.build() + FlashcardBankExtraSeed.build()
        fDao.insertAllIgnore(flashcards)
        flashcards.forEach { c ->
            fDao.updateContent(
                id = c.id,
                front = c.front,
                back = c.back,
                codeBadge = c.codeBadge,
                memoryHook = c.memoryHook,
                diagramType = c.diagramType,
            )
        }

        val now = System.currentTimeMillis()
        val packs = IfrCategory.entries.map { cat ->
            StudyPackEntity(
                id = "pack_${cat.id}",
                category = cat.id,
                title = cat.title,
                subtitle = cat.subtitle,
                versionTag = cat.versionTag,
                sizeKb = cat.sizeKb + 210,
                isOfflineReady = true,
                lastVerifiedAt = now,
            )
        }
        studyPackDao().insertAllIgnore(packs)
        studyPackDao().updateAllVersionTags("v2026.15")
    }

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plate_progress` (
                        `plateId` TEXT NOT NULL,
                        `studiedAt` INTEGER NOT NULL,
                        `bestScorePercent` INTEGER NOT NULL,
                        `lastScorePercent` INTEGER NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `lastCompletedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`plateId`)
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `questions` ADD COLUMN `acsCode` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `questions` ADD COLUMN `userNote` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `userNote` TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: IfrDatabase? = null

        fun getInstance(context: Context): IfrDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IfrDatabase::class.java,
                    "ifr_deck_offline.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
