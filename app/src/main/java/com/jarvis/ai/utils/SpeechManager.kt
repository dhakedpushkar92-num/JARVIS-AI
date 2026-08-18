package com.jarvis.ai.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeechManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude

    var onResult: ((String) -> Unit)? = null
    var onError: ((String) -> Unit)? = null
    var onSpeakDone: (() -> Unit)? = null

    // Jarvis Hindi voice phrases for sweetness
    private val greetings = listOf(
        "जी हाँ, मैं तैयार हूँ।",
        "बताइए, मैं सुन रहा हूँ।",
        "आपकी सेवा में हाज़िर हूँ।"
    )

    init {
        initTTS()
    }

    private fun initTTS() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
                setupHindiVoice()

                textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }
                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        onSpeakDone?.invoke()
                    }
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
            }
        }
    }

    private fun setupHindiVoice() {
        val tts = textToSpeech ?: return

        // Try to find best Hindi male voice
        val availableVoices = tts.voices ?: emptySet()

        // Priority: hi-IN male network voice > hi-IN voice > fallback
        val hindiVoice = availableVoices
            .filter { voice ->
                voice.locale.language == "hi" &&
                !voice.isNetworkConnectionRequired.not() // prefer network (better quality)
            }
            .maxByOrNull { voice ->
                var score = 0
                if (voice.locale.country == "IN") score += 10
                if (voice.name.contains("male", ignoreCase = true)) score += 5
                if (!voice.isNetworkConnectionRequired) score += 3 // offline voices get bonus too
                if (voice.quality >= Voice.QUALITY_NORMAL) score += voice.quality
                score
            }

        if (hindiVoice != null) {
            tts.voice = hindiVoice
        } else {
            // Fallback: set Hindi locale directly
            val result = tts.setLanguage(Locale("hi", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Final fallback: English with Indian accent attempt
                tts.setLanguage(Locale.forLanguageTag("en-IN"))
            }
        }

        // Sweet, deep Jarvis voice settings
        tts.setPitch(0.80f)        // Slightly deeper — masculine
        tts.setSpeechRate(0.88f)   // Slightly slower — calm & clear
    }

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError?.invoke("Speech recognition not available")
            return
        }

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _isListening.value = true
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                _amplitude.value = (rmsdB / 10f).coerceIn(0f, 1f)
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                _isListening.value = false
                _amplitude.value = 0f
            }
            override fun onError(error: Int) {
                _isListening.value = false
                _amplitude.value = 0f
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "माफ़ करें, मैं समझ नहीं पाया। दोबारा बोलिए।"
                    SpeechRecognizer.ERROR_NETWORK -> "नेटवर्क की समस्या है, सर।"
                    SpeechRecognizer.ERROR_AUDIO -> "ऑडियो में त्रुटि हुई।"
                    else -> "पहचान में समस्या: $error"
                }
                onError?.invoke(msg)
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                if (text.isNotBlank()) onResult?.invoke(text)
                _isListening.value = false
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        // Accept both Hindi and English input
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            // Accept English too (Hinglish support)
            putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf("en-IN", "en-US"))
        }

        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _isListening.value = false
        _amplitude.value = 0f
    }

    fun speak(text: String) {
        if (!isTtsReady) return
        // Remove command tags
        val cleanText = text.replace(Regex("""\[COMMAND:(\{.*?\})\]"""), "").trim()
        if (cleanText.isBlank()) return

        // Add SSML-style pauses for natural speech using TextToSpeech params
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "jarvis_speech")
            // Slightly raise volume for clarity
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            putFloat(TextToSpeech.Engine.KEY_PARAM_PAN, 0.0f)
        }

        textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, "jarvis_speech")
    }

    fun speakHindi(text: String) {
        speak(text)
    }

    // Speak a random sweet greeting
    fun speakGreeting() {
        speak(greetings.random())
    }

    fun stopSpeaking() {
        textToSpeech?.stop()
        _isSpeaking.value = false
    }

    // Get available Hindi voices info (for settings screen)
    fun getAvailableHindiVoices(): List<String> {
        return textToSpeech?.voices
            ?.filter { it.locale.language == "hi" }
            ?.map { "${it.name} (${if (it.isNetworkConnectionRequired) "online" else "offline"})" }
            ?: emptyList()
    }

    fun destroy() {
        speechRecognizer?.destroy()
        textToSpeech?.shutdown()
    }
}
