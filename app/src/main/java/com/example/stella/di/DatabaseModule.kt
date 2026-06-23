package com.example.stella.di

import android.content.Context
import androidx.room.Room
import com.example.stella.data.local.StellaDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StellaDatabase {
        return Room.databaseBuilder(
            context,
            StellaDatabase::class.java,
            "stella_database"
        ).build()
    }
}
