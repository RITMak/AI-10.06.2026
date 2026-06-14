package com.aichat.core.di

import com.aichat.core.data.repository.ChatRepositoryImpl
import com.aichat.core.data.repository.MessageRepositoryImpl
import com.aichat.core.data.repository.ModelRepositoryImpl
import com.aichat.core.domain.repository.ChatRepository
import com.aichat.core.domain.repository.MessageRepository
import com.aichat.core.domain.repository.ModelRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(impl: MessageRepositoryImpl): MessageRepository

    @Binds
    @Singleton
    abstract fun bindModelRepository(impl: ModelRepositoryImpl): ModelRepository
}