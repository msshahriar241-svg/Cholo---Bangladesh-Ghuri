package com.example.cholo___bangladesh_ghuri.data.ai

import android.util.Log
import com.example.cholo___bangladesh_ghuri.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "TripAI"
    private val MODELS = listOf("gemini-2.5-flash-lite", "gemini-2.5-flash", "gemini-3.1-flash-lite")

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .callTimeout(40, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ask(prompt: String): String? = withContext(Dispatchers.IO) {
        val key = BuildConfig.GEMINI_API_KEY
        if (key.isBlank()) return@withContext null
        for (m in MODELS) {
            val body = buildJsonObject {
                putJsonArray("contents") {
                    addJsonObject { putJsonArray("parts") { addJsonObject { put("text", prompt) } } }
                }
                putJsonObject("generationConfig") {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.4)
                    if (m.startsWith("gemini-2.5")) {
                        putJsonObject("thinkingConfig") { put("thinkingBudget", 0) }
                    }
                }
            }.toString().toRequestBody("application/json".toMediaType())
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$m:generateContent"
            val req = Request.Builder().url(url).header("x-goog-api-key", key).post(body).build()
            val t0 = System.currentTimeMillis()
            val res = runCatching {
                http.newCall(req).execute().use { it.code to it.body?.string().orEmpty() }
            }.onFailure { Log.e(TAG, "MODEL $m FAILED: ${it.message}") }.getOrNull()
            if (res != null) {
                val (code, text) = res
                Log.d(TAG, "MODEL $m STATUS: $code in ${System.currentTimeMillis() - t0} ms")
                if (code in 200..299) {
                    val out = parse(text)
                    if (out != null) return@withContext out
                } else {
                    Log.e(TAG, "MODEL $m ERROR $code: ${text.take(200)}")
                    if (code == 401 || code == 403) return@withContext null
                }
            }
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