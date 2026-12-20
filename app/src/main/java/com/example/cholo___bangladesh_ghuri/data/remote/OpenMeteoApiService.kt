package com.example.cholo___bangladesh_ghuri.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.json.JSONObject
import retrofit2.http.GET
import retrofit2.http.Query
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class OpenMeteoResponse(
    @SerialName("current_weather") val currentWeather: CurrentWeather? = null,
    val daily: DailyForecast? = null,
)

@Serializable
data class CurrentWeather(
    val temperature: Double? = null,
    @SerialName("weathercode") val weatherCode: Int? = null,
)

@Serializable
data class DailyForecast(
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int>? = null,
)

interface OpenMeteoApiService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("daily") daily: String = "precipitation_probability_max",
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoResponse
}

data class WeatherSummary(
    val temperatureC: Int,
    val conditionLabel: String,
    val precipitationProbability: Int,
    val needsRainGear: Boolean,
) {
    val badgeText: String get() = "${temperatureC}°C $conditionLabel"
}

object BangladeshCoordinates {
    private val spots = listOf(
        "sylhet" to (24.8949 to 91.8687),
        "cox" to (21.4272 to 92.0058),
        "sreemangal" to (24.3065 to 91.7296),
        "bandarban" to (22.1953 to 92.2184),
        "kushtia" to (23.9013 to 89.1205),
        "rajshahi" to (24.3745 to 88.6042),
        "rangamati" to (22.7324 to 92.2985),
        "bogura" to (24.8465 to 89.3776),
        "bogra" to (24.8465 to 89.3776),
        "khulna" to (22.8456 to 89.5403),
        "sundarban" to (22.8456 to 89.5403),
        "barishal" to (22.7010 to 90.3535),
        "barisal" to (22.7010 to 90.3535),
        "kuakata" to (21.8133 to 90.1209),
        "sajek" to (23.3800 to 92.2931),
        "dhaka" to (23.8103 to 90.4125),
    )

    fun forDestination(dest: String): Pair<Double, Double> {
        val d = dest.lowercase()
        return spots.firstOrNull { d.contains(it.first) }?.second ?: (23.8103 to 90.4125)
    }

    fun conditionLabelForCode(code: Int): String = when (code) {
        0 -> "Sunny"
        1, 2, 3 -> "Partly Cloudy"
        45, 48 -> "Foggy"
        in 51..57 -> "Drizzle"
        in 61..67 -> "Rainy"
        in 80..82 -> "Showers"
        in 95..99 -> "Thunderstorm"
        else -> "Cloudy"
    }
}

object OpenMeteoClient {
    fun fetchWeatherSummary(
        destination: String,
        latitude: Double,
        longitude: Double,
    ): WeatherSummary {
        return runCatching {
            val endpoint =
                "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude" +
                        "&current_weather=true&daily=precipitation_probability_max&timezone=auto"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val current = json.getJSONObject("current_weather")
            val temp = current.getDouble("temperature").toInt()
            val code = current.getInt("weathercode")
            val rain = json.getJSONObject("daily")
                .getJSONArray("precipitation_probability_max")
                .optInt(0, 15)

            WeatherSummary(
                temperatureC = temp,
                conditionLabel = BangladeshCoordinates.conditionLabelForCode(code),
                precipitationProbability = rain,
                needsRainGear = rain >= 45 || code in 51..99,
            )
        }.getOrElse {
            defaultSummary()
        }
    }

    fun summary(dest: String): WeatherSummary {
        val (lat, lon) = BangladeshCoordinates.forDestination(dest)
        return fetchWeatherSummary(destination = dest, latitude = lat, longitude = lon)
    }

    private fun defaultSummary() = WeatherSummary(
        temperatureC = 28,
        conditionLabel = "Sunny",
        precipitationProbability = 15,
        needsRainGear = false,
    )
}