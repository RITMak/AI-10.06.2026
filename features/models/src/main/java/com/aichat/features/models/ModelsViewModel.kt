package com.aichat.features.models

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.core.data.datastore.SettingsDataStore
import com.aichat.core.domain.model.AiModelDomain
import com.aichat.core.domain.repository.ModelRepository
import com.aichat.core.domain.usecase.CreateChatUseCase
import com.aichat.core.domain.usecase.GetModelsUseCase
import com.aichat.core.model.AiProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ModelsViewModel @Inject constructor(
    private val getModelsUseCase: GetModelsUseCase,
    private val createChatUseCase: CreateChatUseCase,
    private val modelRepository: ModelRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModelsUiState())
    val uiState: StateFlow<ModelsUiState> = _uiState.asStateFlow()

    init {
        loadModels()
    }

    fun selectProvider(provider: AiProvider) {
        Log.d("ModelsVM", "selectProvider: $provider -> clearing models")
        _uiState.value = _uiState.value.copy(
            selectedProvider = provider,
            models = emptyList(),
            selectedModelForCreate = null,
            isDropdownExpanded = false,
            error = null
        )
        loadModels()
    }

    fun setFilter(filter: ModelFilter) {
        _uiState.value = _uiState.value.copy(
            filter = filter,
            selectedModelForCreate = null,
            isDropdownExpanded = false
        )
    }

    fun selectModelForCreate(model: AiModelDomain) {
        _uiState.value = _uiState.value.copy(
            selectedModelForCreate = model,
            isDropdownExpanded = false
        )
    }

    fun toggleDropdown() {
        _uiState.value = _uiState.value.copy(
            isDropdownExpanded = !_uiState.value.isDropdownExpanded
        )
    }

    fun dismissDropdown() {
        _uiState.value = _uiState.value.copy(isDropdownExpanded = false)
    }

    fun createChat(onChatCreated: (chatId: String) -> Unit) {
        val model = _uiState.value.selectedModelForCreate ?: return
        viewModelScope.launch {
            val chat = createChatUseCase(model.provider, model.id)
            onChatCreated(chat.id)
        }
    }

    private fun loadModels() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val state = _uiState.value
                // get api key from DataStore
                val apiKey = when (state.selectedProvider) {
                    AiProvider.OPENROUTER -> settingsDataStore.openRouterApiKey.first() ?: ""
                    AiProvider.DEEPSEEK -> settingsDataStore.deepSeekApiKey.first() ?: ""
                }
                Log.d("ModelsVM", "loadModels provider=${state.selectedProvider} apiKey=${apiKey.take(8)}...")

                val models = modelRepository.fetchModelsFromNetwork(state.selectedProvider, apiKey)
                Log.d("ModelsVM", "loadModels before save: models.size=${models.size}")
                _uiState.value = _uiState.value.copy(
                    models = models,
                    isLoading = false,
                    selectedModelForCreate = null,
                    isDropdownExpanded = false
                )
                // read back to verify
                val afterSaveCount = _uiState.value.models.size
                val free = models.count { it.isFree }
                val paid = models.count { !it.isFree }
                Log.d("ModelsVM", "loadModels done: provider=${state.selectedProvider.name} total=${models.size} free=$free paid=$paid afterSaveInState=$afterSaveCount")
            } catch (e: Exception) {
                Log.e("ModelsVM", "loadModels error", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
}