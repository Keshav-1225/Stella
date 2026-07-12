package com.example.stella.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.stella.data.local.StellaDatabase
import com.example.stella.data.local.dao.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val migration1To2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE workout_sessions ADD COLUMN currentStep INTEGER NOT NULL DEFAULT 1"
            )
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StellaDatabase {
        return Room.databaseBuilder(
            context,
            StellaDatabase::class.java,
            "stella_database"
        ).addMigrations(migration1To2).build()
    }

    @Provides
    fun provideWorkoutDao(database: StellaDatabase): WorkoutDao {
        return database.workoutDao()
    }
}
