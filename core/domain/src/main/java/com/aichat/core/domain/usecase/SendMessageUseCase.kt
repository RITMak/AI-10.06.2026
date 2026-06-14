package com.aichat.core.domain.usecase

import com.aichat.core.common.util.TextCleaner
import com.aichat.core.domain.model.MessageDomain
import com.aichat.core.domain.repository.MessageRepository
import com.aichat.core.domain.service.AiProviderService
import com.aichat.core.model.AiProvider
import com.aichat.core.model.Role
import java.util.UUID
import javax.inject.Inject

data class SendMessageResult(
    val userMessage: MessageDomain,
    val assistantMessage: MessageDomain
)

class SendMessageUseCase @Inject constructor(
    private val messageRepository: MessageRepository,
    private val aiProviders: Map<String, @JvmSuppressWildcards AiProviderService>
) {
    suspend operator fun invoke(
        chatId: String,
        text: String,
        provider: AiProvider,
        modelId: String,
        messagesHistory: List<MessageDomain>,
        customApiKey: String
    ): SendMessageResult {
        val now = System.currentTimeMillis()
        val cleanText = TextCleaner.clean(text)

        val userMessage = MessageDomain(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            role = Role.USER,
            text = text,
            textClean = cleanText,
            createdAt = now
        )
        messageRepository.insertMessage(userMessage)

        val providerService = aiProviders[provider.name]
            ?: throw IllegalArgumentException("No provider service for ${provider.name}")

        // Use textClean from history, filter out messages that become empty after cleaning
        val cleanHistory = messagesHistory
            .filter { TextCleaner.isEmptyAfterClean(it.text).not() }
            .map { it.copy(text = it.textClean.ifBlank { it.text }) }

        val cleanUserMessage = userMessage.copy(text = cleanText)

        val result = providerService.chat(
            apiKey = customApiKey,
            modelId = modelId,
            messages = cleanHistory + cleanUserMessage
        )

        val assistantMessage = MessageDomain(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            role = Role.ASSISTANT,
            text = result.fullText,
            textClean = TextCleaner.clean(result.fullText),
            totalTokens = result.totalTokens,
            promptTokens = result.promptTokens,
            completionTokens = result.completionTokens,
            costUsd = result.costUsd,
            promptCost = result.promptCost,
            completionCost = result.completionCost,
            createdAt = System.currentTimeMillis()
        )

        return SendMessageResult(userMessage, assistantMessage)
    }
}
