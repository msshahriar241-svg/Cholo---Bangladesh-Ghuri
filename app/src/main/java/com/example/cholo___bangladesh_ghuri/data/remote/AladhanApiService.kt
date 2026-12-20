package com.example.cholo___bangladesh_ghuri.data.remote

import com.example.cholo___bangladesh_ghuri.domain.model.PrayerWindow
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class AladhanTimings(
    val Fajr: String = "",
    val Sunrise: String = "",
    val Dhuhr: String = "",
    val Asr: String = "",
    val Maghrib: String = "",
    val Isha: String = "",
)

object AladhanClient {
    fun fetchTimingsByCity(
        city: String,
        country: String = "Bangladesh",
        method: Int = 1,
    ): AladhanTimings? {
        val encodedCity = URLEncoder.encode(city, "UTF-8")
        val encodedCountry = URLEncoder.encode(country, "UTF-8")
        val endpoint =
            "https://api.aladhan.com/v1/timingsByCity?city=$encodedCity&country=$encodedCountry&method=$method"

        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
        }

        return try {
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val timingsJson = JSONObject(body)
                .optJSONObject("data")
                ?.optJSONObject("timings")
                ?: return null

            AladhanTimings(
                Fajr = timingsJson.optString("Fajr"),
                Sunrise = timingsJson.optString("Sunrise"),
                Dhuhr = timingsJson.optString("Dhuhr"),
                Asr = timingsJson.optString("Asr"),
                Maghrib = timingsJson.optString("Maghrib"),
                Isha = timingsJson.optString("Isha"),
            )
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    fun timings(city: String): AladhanTimings? =
        fetchTimingsByCity(city = city, country = "Bangladesh", method = 1)
}

object AladhanPrayerHelper {
    fun toPrayerWindows(t: AladhanTimings): List<PrayerWindow> = listOf(
        window("Fajr", t.Fajr, 20, 5 * 60 + 5),
        window("Dhuhr", t.Dhuhr, 25, 12 * 60 + 8),
        window("Asr", t.Asr, 20, 16 * 60 + 15),
        window("Maghrib", t.Maghrib, 20, 17 * 60 + 42),
        window("Isha", t.Isha, 25, 19 * 60),
    )

    fun defaultBangladeshWindows(): List<PrayerWindow> = listOf(
        PrayerWindow("Fajr", 5 * 60 + 5, 5 * 60 + 25),
        PrayerWindow("Dhuhr", 12 * 60 + 8, 12 * 60 + 33),
        PrayerWindow("Asr", 16 * 60 + 15, 16 * 60 + 35),
        PrayerWindow("Maghrib", 17 * 60 + 42, 18 * 60 + 2),
        PrayerWindow("Isha", 19 * 60, 19 * 60 + 25),
    )

    private fun window(
        name: String,
        rawTime: String,
        durationMinutes: Int,
        fallbackMinute: Int,
    ): PrayerWindow {
        val cleaned = rawTime.substringBefore(" ").trim()
        val parts = cleaned.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()
        val m = parts.getOrNull(1)?.toIntOrNull()
        val start = if (h != null && m != null && h in 0..23 && m in 0..59) {
            h * 60 + m
        } else {
            fallbackMinute
        }.coerceIn(0, 1439)
        return PrayerWindow(name, start, (start + durationMinutes).coerceAtMost(1439))
    }
}