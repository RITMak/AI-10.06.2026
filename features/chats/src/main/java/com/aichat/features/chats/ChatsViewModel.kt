package com.aichat.features.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.core.domain.model.ChatDomain
import com.aichat.core.domain.usecase.CreateChatUseCase
import com.aichat.core.domain.usecase.DeleteChatUseCase
import com.aichat.core.domain.usecase.GetChatsUseCase
import com.aichat.core.model.AiProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatsViewModel @Inject constructor(
    private val getChatsUseCase: GetChatsUseCase,
    private val createChatUseCase: CreateChatUseCase,
    private val deleteChatUseCase: DeleteChatUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatsUiState())
    val uiState: StateFlow<ChatsUiState> = _uiState.asStateFlow()

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            getChatsUseCase().collect { chats ->
                _uiState.value = _uiState.value.copy(chats = chats)
            }
        }
    }

    fun createChat(provider: AiProvider = AiProvider.OPENROUTER, modelId: String): ChatDomain? {
        var created: ChatDomain? = null
        viewModelScope.launch {
            created = createChatUseCase(provider, modelId)
        }
        return created
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            deleteChatUseCase(chatId)
        }
    }
}