package com.aichat.features.chat

import com.aichat.core.domain.model.MessageDomain

data class ChatUiState(
    val messages: List<MessageDomain> = emptyList(),
    val modelName: String = "",
    val totalTokens: Int = 0,
    val totalCost: Double = 0.0,
    val contextLimit: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val streamingText: String? = null
)
