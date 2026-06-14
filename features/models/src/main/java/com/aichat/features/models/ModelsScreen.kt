package com.aichat.features.models

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aichat.core.domain.model.AiModelDomain
import com.aichat.core.model.AiProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelsScreen(
    onBack: () -> Unit,
    onModelSelected: (chatId: String) -> Unit = {},
    viewModel: ModelsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val filteredModels by remember {
        derivedStateOf {
            when (uiState.filter) {
                ModelFilter.FREE -> uiState.models.filter { it.isFree }
                ModelFilter.PAID -> uiState.models.filter { !it.isFree }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Выбор модели") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Error message
            if (uiState.error != null) {
                Text(
                    text = "Ошибка: ${uiState.error}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Provider selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiProvider.entries.forEach { provider ->
                    FilterChip(
                        selected = uiState.selectedProvider == provider,
                        onClick = { viewModel.selectProvider(provider) },
                        label = { Text(provider.displayName) },
                        enabled = !uiState.isLoading
                    )
                }
            }

            // Free/Paid filter chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModelFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = uiState.filter == filter,
                        onClick = { viewModel.setFilter(filter) },
                        label = {
                            Text(
                                when (filter) {
                                    ModelFilter.FREE -> "Бесплатные"
                                    ModelFilter.PAID -> "Платные"
                                }
                            )
                        },
                        enabled = !uiState.isLoading
                    )
                }
            }

            // Dropdown or loading/empty state
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val selectedModel = uiState.selectedModelForCreate

                ExposedDropdownMenuBox(
                    expanded = uiState.isDropdownExpanded,
                    onExpandedChange = {
                        if (!uiState.isLoading) {
                            viewModel.toggleDropdown()
                        }
                    }
                ) {
                    OutlinedTextField(
                        value = selectedModel?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        placeholder = { Text("Выберите модель") },
                        trailingIcon = {
                            Icon(
                                imageVector = if (uiState.isDropdownExpanded)
                                    Icons.Default.KeyboardArrowUp
                                else
                                    Icons.Default.KeyboardArrowDown,
                                contentDescription = "Toggle dropdown"
                            )
                        },
                        textStyle = if (selectedModel != null)
                            MaterialTheme.typography.bodyLarge
                        else
                            MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                    )

                    ExposedDropdownMenu(
                        expanded = uiState.isDropdownExpanded,
                        onDismissRequest = { viewModel.dismissDropdown() }
                    ) {
                        if (filteredModels.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when (uiState.filter) {
                                            ModelFilter.FREE -> "Нет бесплатных моделей"
                                            ModelFilter.PAID -> "Нет платных моделей"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = {}
                            )
                        } else {
                            filteredModels.forEach { model ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = model.name,
                                                    style = MaterialTheme.typography.bodyLarge
                                                )
                                                Text(
                                                    text = "Context: ${model.contextLength} tokens",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (model == uiState.selectedModelForCreate) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    },
                                    onClick = { viewModel.selectModelForCreate(model) }
                                )
                            }
                        }
                    }
                }
            }

            // Create chat button
            Button(
                onClick = { viewModel.createChat { chatId -> onModelSelected(chatId) } },
                enabled = uiState.selectedModelForCreate != null && !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Создать чат")
            }
        }
    }
}