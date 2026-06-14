package com.aichat.features.models

import com.aichat.core.domain.model.AiModelDomain
import com.aichat.core.model.AiProvider

enum class ModelFilter {
    FREE, PAID
}

data class ModelsUiState(
    val selectedProvider: AiProvider = AiProvider.OPENROUTER,
    val models: List<AiModelDomain> = emptyList(),
    val selectedModelForCreate: AiModelDomain? = null,
    val isLoading: Boolean = false,
    val filter: ModelFilter = ModelFilter.FREE,
    val isDropdownExpanded: Boolean = false,
    val error: String? = null
)
