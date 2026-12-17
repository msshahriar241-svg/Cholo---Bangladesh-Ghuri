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

    private val http = OkHttpClient.Builder()
        .callTimeout(40, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private const val URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent"

    suspend fun ask(prompt: String): String? = withContext(Dispatchers.IO) {

        val apiKey = BuildConfig.GEMINI_KEY

        // STEP A: Check whether the API key is available
        if (apiKey.isBlank()) {
            Log.e(TAG, "ERROR: GEMINI_KEY is EMPTY")
            return@withContext null
        }

        Log.d(TAG, "API key is loaded. Length: ${apiKey.length}")

        // STEP B: Build request
        val requestJson = buildJsonObject {
            putJsonArray("contents") {
                addJsonObject {
                    putJsonArray("parts") {
                        addJsonObject {
                            put("text", prompt)
                        }
                    }
                }
            }

            putJsonObject("generationConfig") {
                put("responseMimeType", "application/json")
                put("temperature", 0.4)
            }
        }

        val body = requestJson.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(URL)
            .header("x-goog-api-key", apiKey)
            .post(body)
            .build()

        // STEP C: Send request and inspect the response
        try {
            http.newCall(request).execute().use { response ->

                val responseText = response.body?.string().orEmpty()

                Log.d(TAG, "HTTP STATUS: ${response.code}")
                Log.d(TAG, "RAW RESPONSE: $responseText")

                if (!response.isSuccessful) {
                    Log.e(TAG, "GEMINI HTTP ERROR: ${response.code}")
                    return@use null
                }

                // STEP D: Extract generated text
                try {
                    val root = json.parseToJsonElement(responseText)
                        .jsonObject

                    val text = root["candidates"]
                        ?.jsonArray
                        ?.firstOrNull()
                        ?.jsonObject
                        ?.get("content")
                        ?.jsonObject
                        ?.get("parts")
                        ?.jsonArray
                        ?.firstOrNull()
                        ?.jsonObject
                        ?.get("text")
                        ?.jsonPrimitive
                        ?.content

                    if (text.isNullOrBlank()) {
                        Log.e(TAG, "ERROR: No generated text found in response")
                        Log.e(TAG, "Check candidates, finishReason and promptFeedback")
                        return@use null
                    }

                    Log.d(TAG, "SUCCESS: Gemini generated text")
                    return@use text

                } catch (e: Exception) {
                    Log.e(TAG, "RESPONSE PARSING ERROR", e)
                    return@use null
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "NETWORK OR REQUEST ERROR", e)
            null
        }
    }
}