package com.example.cholo.core.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Provides configured Retrofit and OkHttp instances for optional online sync.
 */
object NetworkModule {
    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun createOkHttpClient(): OkHttpClient = OkHttpClient.Builder().build()

    fun createRetrofit(baseUrl: String, client: OkHttpClient = createOkHttpClient()): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
