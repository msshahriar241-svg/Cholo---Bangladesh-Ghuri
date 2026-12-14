package com.example.cholo.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class OpenMeteoResponse(
    @SerialName("current_weather")
    val currentWeather: CurrentWeatherDto? = null,
    val daily: DailyWeatherDto? = null,
)

@Serializable
data class CurrentWeatherDto(
    val temperature: Double = 28.0,
    @SerialName("weathercode")
    val weatherCode: Int = 0,
)

@Serializable
data class DailyWeatherDto(
    @SerialName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int> = emptyList(),
)

data class WeatherSummary(
    val temperatureC: Int,
    val conditionLabel: String,
    val precipitationProbability: Int,
    val needsRainGear: Boolean,
) {
    val badgeText: String get() = "${temperatureC}°C $conditionLabel"
}

interface OpenMeteoApiService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("daily") daily: String = "precipitation_probability_max",
        @Query("timezone") timezone: String = "Asia/Dhaka",
    ): OpenMeteoResponse
}

object BangladeshCoordinates {
    fun forDestination(destination: String): Pair<Double, Double> {
        val d = destination.lowercase()
        return when {
            "sylhet" in d -> 24.8949 to 91.8687
            "cox" in d -> 21.4272 to 92.0058
            "sreemangal" in d -> 24.3065 to 91.7296
            "bandarban" in d -> 22.1953 to 92.2184
            "kushtia" in d -> 23.9013 to 89.1204
            "rajshahi" in d -> 24.3745 to 88.6042
            "rangamati" in d -> 22.7324 to 92.2985
            "bogura" in d || "bogra" in d -> 24.8481 to 89.3730
            "khulna" in d || "sundarban" in d -> 22.8456 to 89.5403
            "barishal" in d || "barisal" in d -> 22.7010 to 90.3535
            "kuakata" in d -> 21.8178 to 90.1190
            "sajek" in d -> 23.3818 to 92.2938
            "chattogram" in d || "chittagong" in d -> 22.3569 to 91.7832
            "comilla" in d || "cumilla" in d -> 23.4607 to 91.1809
            "mymensingh" in d -> 24.7471 to 90.4203
            "dinajpur" in d -> 25.6217 to 88.6354
            else -> 23.8103 to 90.4125 // Dhaka
        }
    }

    fun conditionLabelForCode(code: Int): String = when (code) {
        0 -> "Sunny"
        1, 2 -> "Partly Cloudy"
        3 -> "Cloudy"
        in 51..67, in 80..82 -> "Rainy"
        in 95..99 -> "Thunderstorm"
        else -> "Mild"
    }
}
