package com.jarvis.ai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.ai.data.repository.JarvisRepository
import com.jarvis.ai.domain.model.JarvisCommand
import com.jarvis.ai.domain.model.JarvisState
import com.jarvis.ai.domain.model.Message
import com.jarvis.ai.utils.CommandExecutor
import com.jarvis.ai.utils.CommandParser
import com.jarvis.ai.utils.SpeechManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JarvisViewModel @Inject constructor(
    private val repository: JarvisRepository,
    private val speechManager: SpeechManager,
    private val commandExecutor: CommandExecutor
) : ViewModel() {

    private val _uiState = MutableStateFlow(JarvisState())
    val uiState: StateFlow<JarvisState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _streamingResponse = MutableStateFlow("")
    val streamingResponse: StateFlow<String> = _streamingResponse.asStateFlow()

    val isListening = speechManager.isListening
    val isSpeaking = speechManager.isSpeaking
    val amplitude = speechManager.amplitude

    // Hindi Jarvis greeting on startup
    private val startupGreetings = listOf(
        "नमस्कार सर! मैं जार्विस हूँ। आपकी क्या सेवा करूँ?",
        "सुप्रभात सर! जार्विस हाज़िर है। बताइए क्या काम है?",
        "जी सर, जार्विस तैयार है। आज मैं आपकी कैसे मदद करूँ?"
    )

    init {
        loadMessages()
        setupSpeech()
        speakStartupGreeting()
    }

    private fun speakStartupGreeting() {
        viewModelScope.launch {
            delay(2000) // Wait for TTS to init
            speechManager.speak(startupGreetings.random())
        }
    }

    private fun loadMessages() {
        viewModelScope.launch {
            repository.messages.collect { msgs ->
                _messages.value = msgs
            }
        }
    }

    private fun setupSpeech() {
        speechManager.onResult = { text ->
            _uiState.update { it.copy(currentInput = text) }
            sendMessage(text)
        }
        speechManager.onError = { error ->
            _uiState.update { it.copy(isListening = false) }
            speechManager.speak(error)
        }
        speechManager.onSpeakDone = {
            _uiState.update { it.copy(isSpeaking = false) }
        }
    }

    fun startListening() {
        if (isSpeaking.value) speechManager.stopSpeaking()
        speechManager.startListening()
        _uiState.update { it.copy(isListening = true) }
    }

    fun stopListening() {
        speechManager.stopListening()
        _uiState.update { it.copy(isListening = false) }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        _uiState.update { it.copy(isThinking = true, currentInput = "") }
        _streamingResponse.value = ""

        viewModelScope.launch {
            try {
                repository.sendMessage(text).collect { response ->
                    val cleanResponse = CommandParser.extractTextOnly(response)
                    _streamingResponse.value = cleanResponse
                }

                val finalResponse = _streamingResponse.value
                repository.saveAiResponse(finalResponse)

                val (_, command) = CommandParser.parseCommand(finalResponse)
                if (command !is JarvisCommand.Unknown) {
                    commandExecutor.execute(command)
                }

                // Speak in Hindi
                speechManager.speak(finalResponse)
                _uiState.update { it.copy(isSpeaking = true, isThinking = false) }
                _streamingResponse.value = ""

            } catch (e: Exception) {
                _uiState.update { it.copy(isThinking = false) }
                speechManager.speak("माफ़ करें सर, कुछ तकनीकी समस्या आ गई।")
            }
        }
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(currentInput = text) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            speechManager.speak("बातचीत का इतिहास साफ़ कर दिया गया, सर।")
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.destroy()
    }
}
