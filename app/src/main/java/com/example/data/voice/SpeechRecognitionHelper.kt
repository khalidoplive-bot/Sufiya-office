package com.example.data.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

class SpeechRecognitionHelper(
    private val context: Context,
    private val onResult: (String) -> Unit,
    private val onError: (String) -> Unit,
    private val onListeningStateChanged: (Boolean) -> Unit = {},
    private val onUserStartedSpeaking: () -> Unit = {}
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    private var keepListening = false
    private var currentLanguage = "ENGLISH"
    private val handler = Handler(Looper.getMainLooper())

    fun startListening(language: String) {
        currentLanguage = language
        keepListening = true
        startOneRound()
    }

    private fun startOneRound() {
        if (!keepListening) return
        destroyOnly()
        try {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                handler.postDelayed({ startOneRound() }, 1000)
                return
            }
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(p: Bundle?) { setListening(true) }
                override fun onBeginningOfSpeech() { onUserStartedSpeaking() }
                override fun onRmsChanged(v: Float) {}
                override fun onBufferReceived(b: ByteArray?) {}
                override fun onEndOfSpeech() { setListening(false) }
                override fun onError(error: Int) {
                    setListening(false)
                    // Chup raho ya error aaye - 900ms me KHUD dobara suno, ViewModel ka wait mat karo
                    if (keepListening) handler.postDelayed({ startOneRound() }, 900)
                }
                override fun onResults(results: Bundle?) {
                    setListening(false)
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                    if (text.isNotBlank()) {
                        // Jawab ke liye ruko - ViewModel bolega fir scheduleRestart se wapas aayega
                        // Par agar ViewModel 8 sec me wapas na bulaye to khud hi suno
                        handler.postDelayed({ if (keepListening && !isListening) startOneRound() }, 8000)
                        onResult(text)
                    } else {
                        if (keepListening) handler.postDelayed({ startOneRound() }, 500)
                    }
                }
                override fun onPartialResults(p: Bundle?) {}
                override fun onEvent(a: Int, b: Bundle?) {}
            })
            val locale = if (currentLanguage == "HINDI") Locale("hi", "IN") else Locale.US
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
            }
            speechRecognizer?.startListening(intent)
            setListening(true)
        } catch (_: Exception) {
            if (keepListening) handler.postDelayed({ startOneRound() }, 900)
        }
    }

    fun scheduleRestart(language: String) {
        currentLanguage = language
        keepListening = true
        handler.postDelayed({ startOneRound() }, 400)
    }

    fun stopListening() {
        keepListening = false
        handler.removeCallbacksAndMessages(null)
        try { speechRecognizer?.stopListening() } catch (_: Exception) {}
        destroyOnly()
    }

    fun destroy() {
        keepListening = false
        handler.removeCallbacksAndMessages(null)
        try { speechRecognizer?.destroy() } catch (_: Exception) {}
        speechRecognizer = null
        setListening(false)
    }

    private fun destroyOnly() {
        try { speechRecognizer?.destroy() } catch (_: Exception) {}
        speechRecognizer = null
        isListening = false
    }

    private fun setListening(v: Boolean) {
        if (isListening != v) {
            isListening = v
            onListeningStateChanged(v)
        }
    }
}
