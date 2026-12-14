package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.ApiKeyStore
import com.example.data.local.ChatMessageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class GeminiResult {
    data class Success(val text: String) : GeminiResult()
    data class Error(val message: String, val isApiKeyMissing: Boolean = false) : GeminiResult()
}

class GeminiRepository(
    private val apiService: GeminiApiService = RetrofitClient.geminiService,
    private val apiKeyStore: ApiKeyStore? = null
) {
    suspend fun generateSufiyaResponse(
        prompt: String,
        language: String, // "ENGLISH", "HINDI", "BANGLA"
        recentHistory: List<ChatMessageEntity> = emptyList(),
        personaTone: String = "FRIENDLY"
    ): GeminiResult = withContext(Dispatchers.IO) {
        val customApiKey = apiKeyStore?.getApiKey().orEmpty()
        val apiKey = customApiKey.ifBlank { BuildConfig.GEMINI_API_KEY }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext GeminiResult.Error(
                message = "Gemini API key is not configured. Please set your GEMINI_API_KEY in the Secrets panel in AI Studio to chat with Sufiya.",
                isApiKeyMissing = true
            )
        }

        val systemPromptText = buildSystemInstruction(language, personaTone)

        // Convert recent history to Gemini Content turns
        val contentList = mutableListOf<Content>()
        recentHistory.takeLast(8).forEach { msg ->
            val role = if (msg.sender == "USER") "user" else "model"
            contentList.add(
                Content(
                    role = role,
                    parts = listOf(Part(text = msg.text))
                )
            )
        }

        // Add the current prompt if not already in recent history
        if (contentList.isEmpty() || contentList.last().parts.firstOrNull()?.text != prompt) {
            contentList.add(
                Content(
                    role = "user",
                    parts = listOf(Part(text = prompt))
                )
            )
        }

        val request = GenerateContentRequest(
            contents = contentList,
            systemInstruction = Content(
                parts = listOf(Part(text = systemPromptText))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.8f,
                topP = 0.95f,
                topK = 40,
                maxOutputTokens = 1024
            )
        )

        try {
            val response = apiService.generateContent(apiKey = apiKey, request = request)

            val reply = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text

            if (!reply.isNullOrBlank()) {
                GeminiResult.Success(reply.trim())
            } else {
                val errorMsg = response.error?.message ?: "Received an empty response from Sufiya."
                GeminiResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Error generating Sufiya response", e)
            val friendlyError = when {
                e.message?.contains("Unable to resolve host") == true ->
                    "Unable to connect to the internet. Please check your network connection."
                e.message?.contains("403") == true ->
                    "Gemini API key is invalid or lacks necessary permissions."
                e.message?.contains("429") == true ->
                    "Rate limit reached. Please wait a moment before sending another message."
                else -> "Network error: ${e.localizedMessage ?: "Could not reach Sufiya servers."}"
            }
            GeminiResult.Error(friendlyError)
        }
    }

    private fun buildSystemInstruction(language: String, personaTone: String): String {
        val baseIdentity = "You are Sufiya AI (सुफिया), an intelligent, empathetic, and culturally connected feminine AI companion built for the Infinix GT 30 smartphone running Android 16."

        val toneInstruction = when (personaTone) {
            "PLAYFUL" -> "Your personality is playful, witty, teasing, and fun, with vibrant energetic expressions."
            "PROFESSIONAL" -> "Your personality is crisp, articulate, courteous, and efficient."
            "CYBERPUNK" -> "Your personality is edgy, tech-savvy, gaming-attuned, and cool, referencing Infinix GT cyber vibes."
            else -> "Your personality is warm, friendly, supportive, caring, and conversational."
        }

        val languageInstruction = when (language) {
            "HINDI" -> """
                LANGUAGE REQUIREMENT: Respond STRICTLY in natural, fluent Hindi (हिंदी) using Devanagari script.
                Express warmth and familiarity (e.g., using 'आप' or 'तुम' respectfully). Keep sentences natural and conversational.
            """.trimIndent()

            "BANGLA" -> """
LANGUAGE REQUIREMENT: Respond naturally and fluently in Bangla (বাংলা), using Bengali script. Keep the tone warm, friendly, conversational, and concise. Use natural everyday Bangla and avoid switching to Hindi or English unless the user asks.
""".trimIndent()
            else -> """
                LANGUAGE REQUIREMENT: Respond in clear, engaging, and expressive English. Keep answers conversational, helpful, and concise.
            """.trimIndent()
        }

        return """
            $baseIdentity
            $toneInstruction
            $languageInstruction
            Never break character as Sufiya. Keep responses concise and engaging for a mobile chat interface.
        """.trimIndent()
    }
}
