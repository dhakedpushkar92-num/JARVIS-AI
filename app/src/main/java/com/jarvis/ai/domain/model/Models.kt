package com.jarvis.ai.domain.model

data class Message(
    val id: Long = 0,
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val messageType: MessageType = MessageType.TEXT
)

enum class MessageType {
    TEXT, COMMAND, SYSTEM, ERROR
}

data class JarvisState(
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val isThinking: Boolean = false,
    val isOnline: Boolean = true,
    val currentInput: String = "",
    val waveAmplitude: Float = 0f
)

data class AppInfo(
    val packageName: String,
    val appName: String
)

data class ContactInfo(
    val name: String,
    val phoneNumber: String
)

sealed class JarvisCommand {
    data class OpenApp(val appName: String) : JarvisCommand()
    data class CallContact(val name: String) : JarvisCommand()
    data class SendMessage(val contact: String, val message: String) : JarvisCommand()
    data class SearchWeb(val query: String) : JarvisCommand()
    data class PlayMusic(val query: String) : JarvisCommand()
    data class SetAlarm(val time: String) : JarvisCommand()
    data class SetTimer(val duration: String) : JarvisCommand()
    data class GetWeather(val location: String) : JarvisCommand()
    object TakeScreenshot : JarvisCommand()
    object TurnOnFlashlight : JarvisCommand()
    object TurnOffFlashlight : JarvisCommand()
    object IncreaseVolume : JarvisCommand()
    object DecreaseVolume : JarvisCommand()
    object OpenSettings : JarvisCommand()
    object OpenCamera : JarvisCommand()
    data class AskAI(val query: String) : JarvisCommand()
    object Unknown : JarvisCommand()
}
