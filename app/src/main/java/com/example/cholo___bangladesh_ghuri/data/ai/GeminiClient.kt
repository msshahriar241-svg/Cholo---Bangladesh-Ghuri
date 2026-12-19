package com.example.cholo___bangladesh_ghuri.data.ai

import android.util.Log
import com.example.cholo___bangladesh_ghuri.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "TripAI"
    private const val MODEL = "gemini-3.8-flash"
    private const val URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val http = OkHttpClient.Builder()
        .dns(com.example.cholo___bangladesh_ghuri.core.network.Ipv4First)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ask(prompt: String): String? = withContext(Dispatchers.IO) {
        val key = BuildConfig.GEMINI_API_KEY
        if (key.isBlank()) {
            Log.e(TAG, "GEMINI_API_KEY is EMPTY")
            return@withContext null
        }
        val body = buildJsonObject {
            putJsonArray("contents") {
                addJsonObject { putJsonArray("parts") { addJsonObject { put("text", prompt) } } }
            }
            putJsonObject("generationConfig") {
                put("responseMimeType", "application/json")
                put("temperature", 0.4)
            }
        }.toString().toRequestBody("application/json".toMediaType())

        repeat(2) { attempt ->
            val req = Request.Builder().url(URL).header("x-goog-api-key", key).post(body).build()
            val res = runCatching {
                http.newCall(req).execute().use { it.code to it.body?.string().orEmpty() }
            }.onFailure { Log.e(TAG, "ATTEMPT ${attempt + 1} FAILED", it) }.getOrNull()

            if (res != null) {
                val (code, text) = res
                Log.d(TAG, "HTTP STATUS: $code")
                if (code in 200..299) return@withContext parse(text)
                Log.e(TAG, "HTTP ERROR $code: ${text.take(300)}")
                if (code != 429 && code != 503 && code != 500) return@withContext null
            }
            delay(2000L * (attempt + 1))
        }
        null
    }

    private fun parse(raw: String): String? = runCatching {
        json.parseToJsonElement(raw).jsonObject["candidates"]!!.jsonArray[0].jsonObject["content"]!!
            .jsonObject["parts"]!!.jsonArray
            .mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.content }
            .joinToString("")
            .ifBlank { null }
    }.onFailure { Log.e(TAG, "PARSE ERROR", it) }.getOrNull()
}