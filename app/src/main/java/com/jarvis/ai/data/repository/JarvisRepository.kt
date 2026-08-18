package com.jarvis.ai.data.repository

import com.jarvis.ai.data.local.dao.MessageDao
import com.jarvis.ai.data.local.entity.MessageEntity
import com.jarvis.ai.data.remote.api.GeminiService
import com.jarvis.ai.domain.model.Message
import com.jarvis.ai.domain.model.MessageType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JarvisRepository @Inject constructor(
    private val geminiService: GeminiService,
    private val messageDao: MessageDao
) {
    val messages: Flow<List<Message>> = messageDao.getAllMessages().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun sendMessage(userInput: String): Flow<String> {
        messageDao.insertMessage(
            MessageEntity(
                content = userInput,
                isUser = true,
                messageType = MessageType.TEXT.name
            )
        )
        return geminiService.sendMessage(userInput)
    }

    suspend fun saveAiResponse(response: String) {
        messageDao.insertMessage(
            MessageEntity(
                content = response,
                isUser = false,
                messageType = MessageType.TEXT.name
            )
        )
    }

    suspend fun clearHistory() {
        messageDao.clearAll()
        geminiService.clearHistory()
    }

    private fun MessageEntity.toDomain() = Message(
        id = id,
        content = content,
        isUser = isUser,
        timestamp = timestamp,
        messageType = try { MessageType.valueOf(messageType) } catch (e: Exception) { MessageType.TEXT }
    )
}
