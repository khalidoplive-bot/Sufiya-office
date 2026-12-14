package com.example.data.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale
import com.example.data.remote.GeminiTtsService
import com.example.data.local.ApiKeyStore
import kotlinx.coroutines.*
import android.media.AudioTrack
import android.media.AudioFormat
import android.media.AudioManager

class TextToSpeechHelper(
    private val context: Context,
    private val onSpeakingStateChanged: (Boolean) -> Unit = {},
    private val onInitialized: () -> Unit = {}
) {
    private var androidTts: TextToSpeech? = null
    private var isReady = false
    private var currentVoice = "Ananya - Friendly"
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var audioTrack: AudioTrack? = null
    private val apiKeyStore = ApiKeyStore(context)
    private var speakJob: Job? = null
    private val geminiVoices = listOf("Ananya - Friendly","Ananya - Cute","Aarti - Clear","Kavya - Soft","Diya - Young","Aashi - Sweet")

    init {
        androidTts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                androidTts?.language = Locale("hi","IN")
                androidTts?.setSpeechRate(1.0f)
                androidTts?.setPitch(1.1f)
                onInitialized()
            }
        }
    }

    fun getAvailableVoices(language: String): List<String> = geminiVoices
    fun setVoice(voiceName: String) { if (voiceName.isNotBlank()) currentVoice = voiceName }
    fun getCurrentVoice(): String = currentVoice

    fun speak(text: String, language: String) {
        stop()
        val clean = text.replace(Regex("[*_#`]+"), "").trim()
        if (clean.isEmpty()) return
        speakJob = scope.launch {
            EdgeTtsService.speak(clean, currentVoice) { onSpeakingStateChanged(false) }; return@launch
            withContext(Dispatchers.Main) { android.widget.Toast.makeText(context, "Gemini fail: " + "Edge mode".take(100), android.widget.Toast.LENGTH_LONG).show(); /* ROBOT REMOVED - only Gemini */ }
        }
    }

        private fun speakAndroid(clean: String, language: String) {
        // ROBOT REMOVED - Gemini only
        onSpeakingStateChanged(false)
    }
    private fun playPcm(pcm: ByteArray) {
        try {
            onSpeakingStateChanged(true)
            val track = AudioTrack(AudioManager.STREAM_MUSIC, 24000, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, pcm.size, AudioTrack.MODE_STATIC)
            audioTrack = track
            track.write(pcm, 0, pcm.size)
            track.play()
            // khatam hone ka wait
            Thread.sleep((pcm.size * 1000L / (24000 * 2)))
            track.stop(); track.release()
            onSpeakingStateChanged(false)
        } catch(e: Exception) { onSpeakingStateChanged(false) }
    }
    fun stop() {
        try { speakJob?.cancel() } catch(e: Exception) {}
        try { audioTrack?.stop(); audioTrack?.release(); audioTrack = null } catch(e: Exception) {}
        try { androidTts?.stop() } catch (e: Exception) {}
        onSpeakingStateChanged(false)
    }
    fun shutdown() { stop(); try { androidTts?.shutdown() } catch (e: Exception) {} }
}
