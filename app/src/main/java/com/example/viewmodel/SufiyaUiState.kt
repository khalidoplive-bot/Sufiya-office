package com.example.viewmodel

import com.example.data.local.ChatMessageEntity

enum class AIState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    ERROR
}

enum class AppLanguage {
    ENGLISH,
    HINDI,
    BANGLA
}

enum class AppScreen {
    HOME,
    CHAT,
    VOICE,
    SETTINGS,
    IMAGE,
    WRITE
}

data class SufiyaUiState(
    val messages: List<ChatMessageEntity> = emptyList(),
    val aiState: AIState = AIState.IDLE,
    val currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    val inputText: String = "",
    val isAutoSpeakEnabled: Boolean = true,
    val personaTone: String = "FRIENDLY",
    val errorMessage: String? = null,
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val isVoiceSessionActive: Boolean = false,
    val availableVoices: List<String> = emptyList(),
    val selectedVoiceName: String = "",
    val isGeneratingImage: Boolean = false,
    val generatedImageBase64: String? = null,
    val generatedImageMimeType: String = "image/png",
    val imageErrorMessage: String? = null,
    val currentScreen: AppScreen = AppScreen.HOME
)
