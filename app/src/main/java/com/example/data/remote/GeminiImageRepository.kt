package com.example.data.remote

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.ApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class GeneratedImage(
    val base64: String,
    val mimeType: String
)

sealed class GeminiImageResult {
    data class Success(val image: GeneratedImage) : GeminiImageResult()
    data class Error(val message: String) : GeminiImageResult()
}

class GeminiImageRepository(
    private val apiService: GeminiApiService = RetrofitClient.geminiService,
    private val apiKeyStore: ApiKeyStore
) {
    suspend fun createOrEditImage(
        prompt: String,
        sourceImageBase64: String? = null,
        sourceMimeType: String = "image/jpeg"
    ): GeminiImageResult = withContext(Dispatchers.IO) {
        val savedKey = apiKeyStore.getApiKey()
        val apiKey = savedKey.ifBlank { BuildConfig.GEMINI_API_KEY }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext GeminiImageResult.Error(
                "Gemini API key is missing. Add it in Sufiya Settings."
            )
        }

        if (prompt.isBlank()) {
            return@withContext GeminiImageResult.Error("Please enter an image prompt.")
        }

        val parts = buildList {
            add(Part(text = prompt))
            if (!sourceImageBase64.isNullOrBlank()) {
                add(
                    Part(
                        inlineData = InlineData(
                            mimeType = sourceMimeType,
                            data = sourceImageBase64
                        )
                    )
                )
            }
        }

        try {
            val response = apiService.generateImage(
                apiKey = apiKey,
                request = GenerateContentRequest(
                    contents = listOf(Content(role = "user", parts = parts))
                )
            )

            val responseParts = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                .orEmpty()

            val imagePart = responseParts.firstOrNull {
                !it.inlineData?.data.isNullOrBlank()
            }

            val imageData = imagePart?.inlineData
            if (imageData != null) {
                GeminiImageResult.Success(
                    GeneratedImage(
                        base64 = imageData.data,
                        mimeType = imageData.mimeType
                    )
                )
            } else {
                val textMessage = responseParts.mapNotNull { it.text }
                    .firstOrNull { it.isNotBlank() }
                GeminiImageResult.Error(
                    response.error?.message
                        ?: textMessage
                        ?: "The image model returned no image. Try another prompt."
                )
            }
        } catch (e: Exception) {
            Log.e("GeminiImageRepository", "Image generation failed", e)
            GeminiImageResult.Error(
                when {
                    e.message?.contains("403") == true ->
                        "The API key may not have permission to use this image model."
                    e.message?.contains("429") == true ->
                        "Image generation limit reached. Please try again later."
                    else ->
                        "Image request failed: ${e.localizedMessage ?: "Check your internet connection."}"
                }
            )
        }
    }
}
