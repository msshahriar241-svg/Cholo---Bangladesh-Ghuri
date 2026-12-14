package com.example.cholo.data.remote

import com.example.cholo.domain.model.PrayerWindow
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class AladhanResponse(
    val code: Int = 200,
    val data: AladhanData? = null,
)

@Serializable
data class AladhanData(
    val timings: AladhanTimings? = null,
)

@Serializable
data class AladhanTimings(
    val Fajr: String = "05:05",
    val Dhuhr: String = "12:08",
    val Asr: String = "16:15",
    val Maghrib: String = "17:42",
    val Isha: String = "19:00",
)

interface AladhanApiService {
    @GET("v1/timingsByCity")
    suspend fun getTimingsByCity(
        @Query("city") city: String,
        @Query("country") country: String = "Bangladesh",
        @Query("method") method: Int = 1,
    ): AladhanResponse
}

object AladhanPrayerHelper {
    fun toPrayerWindows(timings: AladhanTimings): List<PrayerWindow> = listOf(
        parseWindow("Fajr", timings.Fajr, 20),
        parseWindow("Dhuhr", timings.Dhuhr, 25),
        parseWindow("Asr", timings.Asr, 20),
        parseWindow("Maghrib", timings.Maghrib, 20),
        parseWindow("Isha", timings.Isha, 25),
    )

    fun defaultBangladeshWindows(): List<PrayerWindow> = toPrayerWindows(AladhanTimings())

    private fun parseWindow(name: String, hhmm: String, durationMinutes: Int): PrayerWindow {
        val clean = hhmm.substringBefore(" ").trim()
        val parts = clean.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val start = (hour * 60 + minute).coerceIn(0, 1439)
        val end = (start + durationMinutes).coerceAtMost(1439)
        return PrayerWindow(name = name, startMinuteOfDay = start, endMinuteOfDay = end)
    }
}
