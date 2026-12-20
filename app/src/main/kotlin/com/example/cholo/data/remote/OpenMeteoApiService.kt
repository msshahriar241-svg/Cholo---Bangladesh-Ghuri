package com.example.cholo.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class OpenMeteoCurrentWeatherDto(
    val temperature: Double? = null,
    @SerialName("weathercode")
    val weatherCode: Int? = null,
)

@Serializable
data class OpenMeteoDailyDto(
    @SerialName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int> = emptyList(),
)

@Serializable
data class OpenMeteoResponseDto(
    @SerialName("current_weather")
    val currentWeather: OpenMeteoCurrentWeatherDto? = null,
    val daily: OpenMeteoDailyDto? = null,
)

interface OpenMeteoApiService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("daily") daily: String = "precipitation_probability_max",
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoResponseDto
}
