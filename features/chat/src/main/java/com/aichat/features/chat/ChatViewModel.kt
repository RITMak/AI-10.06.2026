package com.aichat.features.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.core.data.datastore.SettingsDataStore
import com.aichat.core.domain.model.ChatDomain
import com.aichat.core.domain.model.MessageDomain
import com.aichat.core.domain.repository.ChatRepository
import com.aichat.core.domain.repository.MessageRepository
import com.aichat.core.domain.repository.ModelRepository
import com.aichat.core.domain.usecase.SendMessageUseCase
import com.aichat.core.model.AiProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val messageRepository: MessageRepository,
    private val modelRepository: ModelRepository,
    private val sendMessageUseCase: SendMessageUseCase,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var currentChat: ChatDomain? = null
    private var userMessageText: String = ""

    fun loadChat(chatId: String) {
        viewModelScope.launch {
            val chat = chatRepository.getChatById(chatId) ?: return@launch
            currentChat = chat

            val cachedModels = modelRepository.getModels(chat.provider)
            val modelForChat = cachedModels.find { it.id == chat.modelId }
            val modelName = modelForChat?.name ?: chat.modelId
            val contextLimit = modelForChat?.contextLength ?: 0

            messageRepository.getMessagesByChatId(chatId).collect { messages ->
                val totalTokens = messages.sumOf { it.totalTokens }
                val totalCost = messages.sumOf { it.costUsd }

                _uiState.value = _uiState.value.copy(
                    messages = messages,
                    modelName = modelName,
                    totalTokens = totalTokens,
                    totalCost = totalCost,
                    contextLimit = contextLimit
                )
            }
        }
    }

    fun updateMessageText(text: String) {
        userMessageText = text
    }

    fun sendMessage() {
        val text = userMessageText.trim()
        if (text.isEmpty() || currentChat == null) return

        val chat = currentChat!!
        _uiState.value = _uiState.value.copy(isLoading = true, error = null, streamingText = null)
        userMessageText = ""

        viewModelScope.launch {
            try {
                // Generate chat title from first message if still default
                val currentTitle = chatRepository.getChatById(chat.id)?.title
                if (currentTitle == "New Chat") {
                    val title = text.take(50).replace("\n", " ")
                    chatRepository.updateChatTitle(chat.id, title)
                }

                // Load messages history (user message NOT yet in DB, useCase will insert it)
                val history = messageRepository.getMessagesByChatId(chat.id).first()

                // Get custom API key from settings
                val customApiKey = when (chat.provider) {
                    AiProvider.OPENROUTER -> settingsDataStore.openRouterApiKey.first() ?: ""
                    AiProvider.DEEPSEEK -> settingsDataStore.deepSeekApiKey.first() ?: ""
                }

                // Send request — useCase inserts user message into DB, returns result
                val result = sendMessageUseCase(
                    chatId = chat.id,
                    text = text,
                    provider = chat.provider,
                    modelId = chat.modelId,
                    messagesHistory = history,
                    customApiKey = customApiKey
                )

                // Streaming animation: type text character by character
                val fullText = result.assistantMessage.text
                _uiState.value = _uiState.value.copy(isLoading = false, streamingText = "")

                for (i in fullText.indices) {
                    val partial = fullText.substring(0, i + 1)
                    _uiState.value = _uiState.value.copy(streamingText = partial)
                    delay(25)
                }

                // Done — insert assistant message into DB, then clear streaming
                messageRepository.insertMessage(result.assistantMessage)
                _uiState.value = _uiState.value.copy(streamingText = null)
            } catch (e: Exception) {
                Log.e("ChatViewModel", "sendMessage failed", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    streamingText = null,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
}