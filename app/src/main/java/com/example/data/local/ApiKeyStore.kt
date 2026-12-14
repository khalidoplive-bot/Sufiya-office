package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.apiKeyDataStore by preferencesDataStore(name = "sufiya_api_settings")

class ApiKeyStore(private val context: Context) {
    companion object {
        private val API_KEY = stringPreferencesKey("custom_gemini_api_key")
        private val VOICE_NAME = stringPreferencesKey("selected_tts_voice")
    }

    suspend fun getApiKey(): String {
        return context.apiKeyDataStore.data.first()[API_KEY].orEmpty()
    }

    suspend fun saveApiKey(apiKey: String) {
        context.apiKeyDataStore.edit { preferences ->
            if (apiKey.isBlank()) {
                preferences.remove(API_KEY)
            } else {
                preferences[API_KEY] = apiKey.trim()
            }
        }
    }

    suspend fun getSelectedVoice(): String {
        return context.apiKeyDataStore.data.first()[VOICE_NAME].orEmpty()
    }

    suspend fun saveSelectedVoice(voiceName: String) {
        context.apiKeyDataStore.edit { preferences ->
            if (voiceName.isBlank()) {
                preferences.remove(VOICE_NAME)
            } else {
                preferences[VOICE_NAME] = voiceName
            }
        }
    }


}