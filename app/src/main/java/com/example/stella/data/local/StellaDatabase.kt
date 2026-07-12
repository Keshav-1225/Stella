package com.example.stella.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.stella.data.local.dao.FinanceDao
import com.example.stella.data.local.dao.WorkoutDao
import com.example.stella.data.local.entity.FinanceAccount
import com.example.stella.data.local.entity.FinanceTransaction
import com.example.stella.data.local.entity.WeightRecord
import com.example.stella.data.local.entity.WorkoutExercise
import com.example.stella.data.local.entity.WorkoutSession
import com.example.stella.data.local.entity.WorkoutSet
import com.example.stella.domain.model.UserConfig

@Database(
    entities = [
        UserConfig::class,
        WorkoutSession::class,
        WorkoutExercise::class,
        WorkoutSet::class,
        WeightRecord::class,
        FinanceAccount::class,
        FinanceTransaction::class
    ],
    version = 4,
    exportSchema = false
)
abstract class StellaDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile
        private var INSTANCE: StellaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE workout_sessions ADD COLUMN currentStep INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE workout_sessions ADD COLUMN isFinished INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS finance_accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        balance REAL NOT NULL,
                        currency TEXT NOT NULL DEFAULT 'INR',
                        icon TEXT NOT NULL,
                        color INTEGER NOT NULL,
                        isHidden INTEGER NOT NULL DEFAULT 0,
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        bankName TEXT,
                        accountNumber TEXT,
                        interestRate REAL
                    )
                """)
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS finance_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        accountId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        amount REAL NOT NULL,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        isSubscription INTEGER NOT NULL DEFAULT 0,
                        date INTEGER NOT NULL,
                        notes TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(accountId) REFERENCES finance_accounts(id) ON DELETE CASCADE
                    )
                """)
                database.execSQL("CREATE INDEX IF NOT EXISTS index_finance_transactions_accountId ON finance_transactions(accountId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_finance_transactions_date ON finance_transactions(date)")
            }
        }

        fun getDatabase(context: Context): StellaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StellaDatabase::class.java,
                    "stella_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}