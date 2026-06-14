package com.aichat.core.di

import android.content.Context
import androidx.room.Room
import com.aichat.core.database.AiChatDatabase
import com.aichat.core.database.dao.ChatDao
import com.aichat.core.database.dao.MessageDao
import com.aichat.core.database.dao.ModelDao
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
    fun provideDatabase(@ApplicationContext context: Context): AiChatDatabase {
        return Room.databaseBuilder(
            context,
            AiChatDatabase::class.java,
            "aichat.db"
        ).build()
    }

    @Provides
    fun provideChatDao(database: AiChatDatabase): ChatDao = database.chatDao()

    @Provides
    fun provideMessageDao(database: AiChatDatabase): MessageDao = database.messageDao()

    @Provides
    fun provideModelDao(database: AiChatDatabase): ModelDao = database.modelDao()
}