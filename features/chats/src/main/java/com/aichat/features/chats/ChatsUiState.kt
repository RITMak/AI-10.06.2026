package com.aichat.features.chats

import com.aichat.core.domain.model.ChatDomain

data class ChatsUiState(
    val chats: List<ChatDomain> = emptyList(),
    val isLoading: Boolean = false
)