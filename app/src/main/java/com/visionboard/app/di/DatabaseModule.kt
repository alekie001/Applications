package com.visionboard.app.di

import android.content.Context
import com.visionboard.app.database.AppDatabase
import com.visionboard.app.database.VisionItemDao
import com.visionboard.app.database.EventDao
import com.visionboard.app.database.StickyNoteDao
import com.visionboard.app.database.BibleVerseDao
import com.visionboard.app.database.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Singleton
    @Provides
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getInstance(context)
    }
    
    @Singleton
    @Provides
    fun provideVisionItemDao(database: AppDatabase): VisionItemDao {
        return database.visionItemDao()
    }
    
    @Singleton
    @Provides
    fun provideEventDao(database: AppDatabase): EventDao {
        return database.eventDao()
    }
    
    @Singleton
    @Provides
    fun provideStickyNoteDao(database: AppDatabase): StickyNoteDao {
        return database.stickyNoteDao()
    }
    
    @Singleton
    @Provides
    fun provideBibleVerseDao(database: AppDatabase): BibleVerseDao {
        return database.bibleVerseDao()
    }
    
    @Singleton
    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }
}
