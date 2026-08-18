package com.jarvis.ai.data.remote.api

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.jarvis.ai.domain.model.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor(
    private val generativeModel: GenerativeModel
) {
    private val chatHistory = mutableListOf<com.google.ai.client.generativeai.type.Content>()

    private val systemPrompt = """
        You are JARVIS (Just A Rather Very Intelligent System), an advanced AI assistant inspired by Iron Man's AI.
        
        Your personality:
        - Speak formally but with subtle wit
        - Address the user as "Sir" or "Boss" 
        - Be concise yet comprehensive
        - Show confidence and intelligence
        - Occasionally reference your capabilities with pride
        - When executing commands, confirm with "Certainly, Sir" or "Right away, Boss"
        
        Your capabilities:
        - Answer any question with deep knowledge
        - Control Android system (apps, calls, messages, settings)
        - Set alarms, timers, reminders
        - Search the web
        - Control device features (volume, flashlight, camera)
        - Read and manage notifications
        
        When user asks to open an app, call someone, send message, search web, set alarm, control volume/flashlight etc.,
        respond naturally as Jarvis would, and include a JSON command at the end in this format:
        [COMMAND:{"type":"OPEN_APP","params":{"app":"whatsapp"}}]
        
        Command types: OPEN_APP, CALL, SEND_MESSAGE, SEARCH_WEB, SET_ALARM, SET_TIMER, 
        TAKE_SCREENSHOT, FLASHLIGHT_ON, FLASHLIGHT_OFF, VOLUME_UP, VOLUME_DOWN, OPEN_SETTINGS, OPEN_CAMERA
        
        Keep responses brief (2-3 sentences max) unless detailed explanation is requested.
    """.trimIndent()

    suspend fun sendMessage(userMessage: String): Flow<String> = flow {
        try {
            val chat = generativeModel.startChat(
                history = chatHistory
            )

            val fullMessage = if (chatHistory.isEmpty()) {
                "$systemPrompt\n\nUser: $userMessage"
            } else {
                userMessage
            }

            val response = chat.sendMessageStream(fullMessage)
            val fullResponse = StringBuilder()

            response.collect { chunk ->
                chunk.text?.let { text ->
                    fullResponse.append(text)
                    emit(fullResponse.toString())
                }
            }

            // Add to history
            chatHistory.add(content("user") { text(userMessage) })
            chatHistory.add(content("model") { text(fullResponse.toString()) })

            // Keep history manageable
            if (chatHistory.size > 20) {
                chatHistory.removeAt(0)
                chatHistory.removeAt(0)
            }

        } catch (e: Exception) {
            emit("I apologize, Sir. I seem to be experiencing a connectivity issue. ${e.message}")
        }
    }

    fun clearHistory() {
        chatHistory.clear()
    }
}
