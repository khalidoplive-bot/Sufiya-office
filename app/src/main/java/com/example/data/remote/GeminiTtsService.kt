package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.ApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import android.util.Base64
import java.util.concurrent.TimeUnit

object GeminiTtsService {
    var lastError: String = ""
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateSpeech(
        context: android.content.Context,
        text: String,
        voiceName: String,
        apiKeyStore: ApiKeyStore? = null
    ): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val custom = try { apiKeyStore?.getApiKey().orEmpty() } catch (e: Exception) { "" }
            val key = custom.ifBlank { BuildConfig.GEMINI_API_KEY }
            if (key.isBlank() || key == "MY_GEMINI_API_KEY") return@withContext null
            val clean = text.replace(Regex("[*_#`]+"), " ").trim().take(900)
            if (clean.isEmpty()) return@withContext null
            val json = JSONObject()
            val contents = org.json.JSONArray()
            val content = JSONObject()
            val parts = org.json.JSONArray()
            parts.put(JSONObject().put("text", "Say in a natural warm feminine voice: $clean"))
            content.put("parts", parts)
            contents.put(content)
            json.put("contents", contents)
            val gen = JSONObject()
            gen.put("responseModalities", org.json.JSONArray().put("AUDIO"))
            val speech = JSONObject()
            val voiceCfg = JSONObject()
            val prebuilt = JSONObject()
            prebuilt.put("voiceName", voiceName)
            voiceCfg.put("prebuiltVoiceConfig", prebuilt)
            speech.put("voiceConfig", voiceCfg)
            gen.put("speechConfig", speech)
            json.put("generationConfig", gen)
            val body = json.toString().toRequestBody("application/json".toMediaType())
            val req = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-tts-preview:generateContent?key=$key")
                .post(body)
                .build()
            val resp = client.newCall(req).execute()
            val str = resp.body?.string() ?: return@withContext null
            if (resp.code == 429) { Thread.sleep(5000); val resp2 = client.newCall(req).execute(); val str2 = resp2.body?.string() ?: return@withContext null; if (resp2.isSuccessful) { val data2 = JSONObject(str2).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getJSONObject("inlineData").getString("data"); return@withContext Base64.decode(data2, Base64.DEFAULT) } }
            if (!resp.isSuccessful) { lastError = "TTS fail ${resp.code} " + str.take(200)
            android.util.Log.e("GeminiTTS", "TTS fail ${resp.code} $str"); return@withContext null }
            val data = JSONObject(str)
                .getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts").getJSONObject(0)
                .getJSONObject("inlineData").getString("data")
            Base64.decode(data, Base64.DEFAULT)
        } catch (e: Exception) {
            android.util.Log.e("GeminiTTS", "TTS error", e)
            null
        }
    }
}
