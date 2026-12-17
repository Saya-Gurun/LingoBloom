package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        LessonProgressEntity::class,
        FlashcardProgressEntity::class,
        StoryProgressEntity::class,
        ModuleQuizResultEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lingoBloomDao(): LingoBloomDao

    companion object {
        const val DATABASE_NAME = "lingobloom.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS module_quiz_results (
                        quizId TEXT NOT NULL PRIMARY KEY,
                        isPassed INTEGER NOT NULL DEFAULT 0,
                        bestScorePercent INTEGER NOT NULL DEFAULT 0,
                        correctAnswers INTEGER NOT NULL DEFAULT 0,
                        totalQuestions INTEGER NOT NULL DEFAULT 0,
                        attemptsCount INTEGER NOT NULL DEFAULT 0,
                        lastTakenAtMs INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN coins INTEGER NOT NULL DEFAULT 15")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN hearts INTEGER NOT NULL DEFAULT 5")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN streakFreezes INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN isXpBoostActive INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN ttsSpeedModeId TEXT NOT NULL DEFAULT 'adaptive'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN darkModeEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN soundEffectsEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN learningGoalNote TEXT NOT NULL DEFAULT 'Percakapan harian & komunikasi kerja'")
                db.execSQL("DROP TABLE IF EXISTS tutor_messages")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS story_progress (
                        storyId TEXT NOT NULL PRIMARY KEY,
                        isUnlocked INTEGER NOT NULL,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        unlockedViaAd INTEGER NOT NULL DEFAULT 0,
                        lastReadAtMs INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN certificateHolderName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN certificateNameChangesUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN certificateIssuedAtMs INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN voicePitchStyleId TEXT NOT NULL DEFAULT 'bright'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN celebrationChimeStyleId TEXT NOT NULL DEFAULT 'crystal'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN autoPlayCompletionVoice INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE story_progress ADD COLUMN isTranslationUnlocked INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val WAL_HYGIENE_CALLBACK = object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                runCatching {
                    // Keep WAL auto-checkpoint compact (~200 pages / ~800 KB) to prevent bloated .db-wal files
                    db.query("PRAGMA wal_autocheckpoint = 200").close()
                }
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME,
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .addCallback(WAL_HYGIENE_CALLBACK)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
