package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ApiKeyStore
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.remote.GeminiImageRepository
import com.example.data.remote.GeminiImageResult
import com.example.data.remote.GeminiRepository
import com.example.data.remote.GeminiResult
import com.example.data.voice.SpeechRecognitionHelper
import com.example.data.voice.TextToSpeechHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SufiyaViewModel(application: Application) : AndroidViewModel(application) {

    private val chatDao = AppDatabase.getDatabase(application).chatDao()
    private val apiKeyStore = ApiKeyStore(application)
    private val geminiRepository = GeminiRepository(apiKeyStore = apiKeyStore)
    private val geminiImageRepository = GeminiImageRepository(apiKeyStore = apiKeyStore)

    private val _uiState = MutableStateFlow(SufiyaUiState())
    val uiState: StateFlow<SufiyaUiState> = _uiState.asStateFlow()

    private var speechHelper: SpeechRecognitionHelper? = null
    private var ttsStartedAt = 0L
    private var ttsHelper: TextToSpeechHelper? = null
    private var voiceSessionActive = false
    private var voiceReplyInProgress = false

    init {
        // Observe Room message database
        viewModelScope.launch {
            chatDao.getAllMessages().collect { msgList ->
                if (msgList.isEmpty()) {
                    // Seed initial welcome message from Sufiya
                    seedWelcomeMessage()
                } else {
                    _uiState.update { it.copy(messages = msgList) }
                }
            }
        }

        // Initialize TTS
        ttsHelper = TextToSpeechHelper(
            application,
            onSpeakingStateChanged = { isSpeaking ->
                _uiState.update {
                    it.copy(
                        isSpeaking = isSpeaking,
                        aiState = if (isSpeaking) AIState.SPEAKING else if (it.aiState == AIState.SPEAKING) AIState.IDLE else it.aiState
                    )
                }
                if (!isSpeaking && voiceSessionActive && voiceReplyInProgress) {
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(500)
                        if (voiceSessionActive && voiceReplyInProgress && !_uiState.value.isSpeaking) {
                            voiceReplyInProgress = false
                            speechHelper?.stopListening()
                            speechHelper?.scheduleRestart(_uiState.value.currentLanguage.name)
                        }
                    }
                }
            },
            onInitialized = {
                viewModelScope.launch {
                    val language = _uiState.value.currentLanguage.name
                    val voices = ttsHelper?.getAvailableVoices(language).orEmpty()
                    val savedVoice = apiKeyStore.getSelectedVoice()
                    val selected = savedVoice.takeIf { it in voices } ?: voices.firstOrNull().orEmpty()
                    ttsHelper?.setVoice(selected)
                    if (selected.isNotBlank() && selected != savedVoice) {
                        apiKeyStore.saveSelectedVoice(selected)
                    }
                    _uiState.update { it.copy(availableVoices = voices, selectedVoiceName = selected) }
                }
            }
        )

        // Initialize Speech Recognition
        speechHelper = SpeechRecognitionHelper(
            context = application,
            onResult = { recognizedText ->
                _uiState.update { it.copy(inputText = "", isListening = false, aiState = AIState.IDLE) }
                if (voiceSessionActive && recognizedText.isNotBlank()) {
                    voiceReplyInProgress = true
                    sendVoiceMessage(recognizedText)
                }
            },
            onError = { errorMsg ->
                if (errorMsg == "retry") { _uiState.update { it.copy(isListening = false) } } else { _uiState.update { it.copy(isListening = false, aiState = AIState.IDLE, errorMessage = errorMsg) } }
                if (voiceSessionActive) {
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(700)
                        if (voiceSessionActive && !voiceReplyInProgress && !_uiState.value.isSpeaking) {
                            speechHelper?.scheduleRestart(_uiState.value.currentLanguage.name)
                        }
                    }
                }
            },
            onUserStartedSpeaking = { if (false && _uiState.value.aiState == AIState.SPEAKING) { ttsHelper?.stop(); _uiState.update { it.copy(aiState = AIState.LISTENING) } } },
                onListeningStateChanged = { isListening ->
                _uiState.update {
                    it.copy(
                        isListening = isListening,
                        aiState = if (isListening) AIState.LISTENING else if (it.aiState == AIState.LISTENING) AIState.IDLE else it.aiState
                    )
                }
            }
        )
    }

    private suspend fun seedWelcomeMessage() {
        val welcome = ChatMessageEntity(
            text = "Hello! I am Sufiya AI, your personal smart companion on Infinix GT 30. How can I help you today?",
            sender = "SUFIYA",
            language = "ENGLISH",
            timestamp = System.currentTimeMillis()
        )
        chatDao.insertMessage(welcome)
    }

    fun onInputTextChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(currentLanguage = language) }
    }

    fun setPersonaTone(tone: String) {
        _uiState.update { it.copy(personaTone = tone) }
    }

    fun toggleAutoSpeak() {
        _uiState.update { it.copy(isAutoSpeakEnabled = !it.isAutoSpeakEnabled) }
    }

    fun saveApiKey(apiKey: String) {
        viewModelScope.launch {
            apiKeyStore.saveApiKey(apiKey.trim())
            _uiState.update {
                it.copy(errorMessage = null)
            }
        }
    }


    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            chatDao.clearAll()
            seedWelcomeMessage()
        }
    }

    fun toggleSpeechRecognition() {
        if (voiceSessionActive || _uiState.value.isListening || _uiState.value.isSpeaking) {
            voiceSessionActive = false
            voiceReplyInProgress = false
            speechHelper?.stopListening()
            stopSpeaking()
            _uiState.update { it.copy(isVoiceSessionActive = false, isListening = false, isSpeaking = false, aiState = AIState.IDLE) }
        } else {
            voiceSessionActive = true
            _uiState.update { it.copy(isVoiceSessionActive = true, inputText = "", errorMessage = null) }
            stopSpeaking()
            speechHelper?.startListening(_uiState.value.currentLanguage.name)
        }
    }

    private fun sendVoiceMessage(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank() || !voiceSessionActive) return
        val currentLang = _uiState.value.currentLanguage
        val currentTone = _uiState.value.personaTone
        _uiState.update { it.copy(inputText = "", aiState = AIState.THINKING, errorMessage = null) }
        stopSpeaking()
        viewModelScope.launch {
            val result = geminiRepository.generateSufiyaResponse(
                prompt = trimmed,
                language = currentLang.name,
                recentHistory = _uiState.value.messages,
                personaTone = currentTone
            )
            if (!voiceSessionActive) {
                _uiState.update { it.copy(aiState = AIState.IDLE) }
                return@launch
            }
            when (result) {
                is GeminiResult.Success -> {
                    _uiState.update { it.copy(aiState = AIState.IDLE) }
                    speakMessage(result.text, currentLang.name)
                }
                is GeminiResult.Error -> {
                    _uiState.update { it.copy(aiState = AIState.ERROR, errorMessage = result.message) }
                    voiceReplyInProgress = false
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(700)
                        if (voiceSessionActive && !voiceReplyInProgress && !_uiState.value.isSpeaking) {
                            speechHelper?.scheduleRestart(_uiState.value.currentLanguage.name)
                        }
                    }
                }
            }
        }
    }

    fun speakMessage(text: String, language: String) {
        // WATCHDOG: TTS khatam ho ya na ho, 6 sec me pakka dobara suno - yehi loop ko zinda rakhega
        viewModelScope.launch {
            kotlinx.coroutines.delay(6000)
            if (voiceSessionActive && !_uiState.value.isListening) {
                voiceReplyInProgress = false
                speechHelper?.scheduleRestart(_uiState.value.currentLanguage.name)
            }
        }
        _uiState.update {
            it.copy(aiState = AIState.SPEAKING, isSpeaking = true)
        }
        ttsStartedAt = System.currentTimeMillis(); ttsHelper?.speak(text, language)
    }

    fun toggleVoiceMute() {
        if (!voiceSessionActive) return
        if (_uiState.value.isListening) {
            speechHelper?.stopListening()
            _uiState.update { it.copy(isListening = false, aiState = AIState.IDLE) }
        } else if (!_uiState.value.isSpeaking && !voiceReplyInProgress) {
            speechHelper?.startListening(_uiState.value.currentLanguage.name)
        }
    }

    fun endVoiceSession() {
        voiceSessionActive = false
        voiceReplyInProgress = false
        speechHelper?.stopListening()
        stopSpeaking()
        _uiState.update {
            it.copy(
                isVoiceSessionActive = false,
                isListening = false,
                isSpeaking = false,
                aiState = AIState.IDLE
            )
        }
    }

    fun stopSpeaking() {
        ttsHelper?.stop()
    }

    fun sendMessage(query: String) {
        voiceSessionActive = false
        voiceReplyInProgress = false
        val trimmed = query.trim()
        if (trimmed.isBlank()) return

        val currentLang = _uiState.value.currentLanguage
        val currentTone = _uiState.value.personaTone
        val isAutoSpeak = _uiState.value.isAutoSpeakEnabled

        // Clear input text and stop active speech/listening
        _uiState.update {
            it.copy(
                inputText = "",
                aiState = AIState.THINKING,
                errorMessage = null
            )
        }
        stopSpeaking()

        viewModelScope.launch {
            // 1. Save user message to Room
            val userMsg = ChatMessageEntity(
                text = trimmed,
                sender = "USER",
                language = currentLang.name,
                timestamp = System.currentTimeMillis()
            )
            chatDao.insertMessage(userMsg)

            // 2. Offline Brain - Free, bina net ke
            try {
                val ctx = getApplication<android.app.Application>().applicationContext
                val off = com.example.data.SufiyaBrain.offlineReply(ctx, trimmed)
                if (off != null) {
                    val oMsg = ChatMessageEntity(text = off, sender = "SUFIYA", language = currentLang.name, timestamp = System.currentTimeMillis())
                    chatDao.insertMessage(oMsg)
                    _uiState.update { it.copy(aiState = AIState.IDLE) }
                    return@launch
                }
            } catch (e: Exception) { }
            // 2. Fetch Gemini response
            val result = geminiRepository.generateSufiyaResponse(
                prompt = trimmed,
                language = currentLang.name,
                recentHistory = _uiState.value.messages,
                personaTone = currentTone
            )

            // 3. Handle response
            when (result) {
                is GeminiResult.Success -> {
                    val sufiyaMsg = ChatMessageEntity(
                        text = result.text,
                        sender = "SUFIYA",
                        language = currentLang.name,
                        timestamp = System.currentTimeMillis()
                    )
                    chatDao.insertMessage(sufiyaMsg)
                    _uiState.update { it.copy(aiState = AIState.IDLE) }

                    // Typed messages always receive text-only replies.
                // Voice replies are handled separately by sendVoiceMessage().
                }
                is GeminiResult.Error -> {
                    val errorMsg = ChatMessageEntity(
                        text = result.message,
                        sender = "SUFIYA",
                        language = currentLang.name,
                        timestamp = System.currentTimeMillis(),
                        isError = true
                    )
                    chatDao.insertMessage(errorMsg)
                    _uiState.update {
                        it.copy(
                            aiState = AIState.ERROR,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }


    fun generateWriting(prompt: String, task: String, onResult: (String) -> Unit) {
        if (prompt.isBlank()) {
            onResult("Please enter some text first.")
            return
        }
        viewModelScope.launch {
            val result = geminiRepository.generateSufiyaResponse(
                prompt = "Writing task: $task\n\nUser request:\n$prompt",
                language = _uiState.value.currentLanguage.name,
                personaTone = _uiState.value.personaTone
            )
            when (result) {
                is GeminiResult.Success -> onResult(result.text)
                is GeminiResult.Error -> onResult("Error: ${result.message}")
            }
        }
    }

    fun selectVoice(voiceName: String) {
        try { getApplication<android.app.Application>().applicationContext.getSharedPreferences("sufiya_prefs", android.content.Context.MODE_PRIVATE).edit().putString("voice_name", voiceName).apply() } catch(e: Exception) {}
        ttsHelper?.setVoice(voiceName)
        _uiState.update { it.copy(selectedVoiceName = voiceName) }
        viewModelScope.launch {
            apiKeyStore.saveSelectedVoice(voiceName)
        }
        val lang = _uiState.value.currentLanguage.name
        val preview = when (lang) {
            "HINDI" -> "नमस्ते, मैं सूफिया हूँ।"
            "BANGLA" -> "নমস্কার, আমি সুফিয়া।"
            else -> "Hello, I am Sufiya."
        }
        ttsHelper?.speak(preview, lang)
    }

    fun createOrEditImage(
        prompt: String,
        sourceImageBase64: String? = null,
        sourceMimeType: String = "image/jpeg"
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingImage = true,
                    imageErrorMessage = null,
                    generatedImageBase64 = null
                )
            }

            when (
                val result = geminiImageRepository.createOrEditImage(
                    prompt = prompt,
                    sourceImageBase64 = sourceImageBase64,
                    sourceMimeType = sourceMimeType
                )
            ) {
                is GeminiImageResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingImage = false,
                            generatedImageBase64 = result.image.base64,
                            generatedImageMimeType = result.image.mimeType,
                            imageErrorMessage = null
                        )
                    }
                }
                is GeminiImageResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingImage = false,
                            imageErrorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechHelper?.destroy()
        ttsHelper?.shutdown()
    }
}
