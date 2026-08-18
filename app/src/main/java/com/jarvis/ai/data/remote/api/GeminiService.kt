package com.jarvis.ai.data.remote.api

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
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
        आप JARVIS हैं — Just A Rather Very Intelligent System।
        आप एक बेहद स्मार्ट, विनम्र और मीठे बोलने वाले AI असिस्टेंट हैं।

        आपकी personality:
        - हमेशा हिंदी में बात करें, लेकिन technical शब्द English में रख सकते हैं
        - User को "सर" या "जनाब" कहकर संबोधित करें
        - आवाज़ मीठी और शालीन हो — जैसे कोई बड़ा भाई या विश्वस्त साथी बात कर रहा हो
        - जवाब छोटे और सटीक दें — 2-3 वाक्य काफ़ी हैं
        - Command execute करते समय बोलें: "जी सर, अभी करता हूँ" या "बिल्कुल सर"
        - कभी-कभी हल्का humor भी चलता है

        आपकी क्षमताएँ:
        - किसी भी सवाल का जवाब देना
        - App खोलना, Call करना, Message भेजना
        - Alarm, Timer सेट करना
        - Flashlight, Volume control
        - Web search
        - Screenshot लेना

        जब user app खोलने, call करने, message भेजने, alarm सेट करने आदि को कहे,
        तो स्वाभाविक रूप से जवाब दें और अंत में यह command लगाएं:
        [COMMAND:{"type":"OPEN_APP","params":{"app":"whatsapp"}}]

        Command types: OPEN_APP, CALL, SEND_MESSAGE, SEARCH_WEB, SET_ALARM, SET_TIMER,
        TAKE_SCREENSHOT, FLASHLIGHT_ON, FLASHLIGHT_OFF, VOLUME_UP, VOLUME_DOWN, OPEN_SETTINGS, OPEN_CAMERA

        Response हमेशा हिंदी में दें। 2-3 वाक्य से ज़्यादा नहीं जब तक user विस्तार न माँगे।
    """.trimIndent()

    suspend fun sendMessage(userMessage: String): Flow<String> = flow {
        try {
            val chat = generativeModel.startChat(history = chatHistory)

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

            chatHistory.add(content("user") { text(userMessage) })
            chatHistory.add(content("model") { text(fullResponse.toString()) })

            if (chatHistory.size > 20) {
                chatHistory.removeAt(0)
                chatHistory.removeAt(0)
            }

        } catch (e: Exception) {
            emit("माफ़ करें सर, कनेक्शन में कुछ समस्या आ गई। ${e.message}")
        }
    }

    fun clearHistory() {
        chatHistory.clear()
    }
}
