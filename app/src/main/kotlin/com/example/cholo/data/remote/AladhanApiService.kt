package com.example.cholo.data.remote

import com.example.cholo.domain.model.PrayerWindow
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class AladhanTimingsDto(
    val Fajr: String? = null,
    val Dhuhr: String? = null,
    val Asr: String? = null,
    val Maghrib: String? = null,
    val Isha: String? = null,
)

@Serializable
data class AladhanDataDto(
    val timings: AladhanTimingsDto? = null,
)

@Serializable
data class AladhanResponseDto(
    val data: AladhanDataDto? = null,
)

interface AladhanApiService {
    @GET("v1/timingsByCity")
    suspend fun getTimingsByCity(
        @Query("city") city: String,
        @Query("country") country: String = "Bangladesh",
        @Query("method") method: Int = 1,
    ): AladhanResponseDto
}

object AladhanPrayerHelper {
    fun toPrayerWindows(timings: AladhanTimingsDto): List<PrayerWindow> {
        val entries = listOfNotNull(
            timings.Fajr?.let { "Fajr" to parseMinutes(it) },
            timings.Dhuhr?.let { "Dhuhr" to parseMinutes(it) },
            timings.Asr?.let { "Asr" to parseMinutes(it) },
            timings.Maghrib?.let { "Maghrib" to parseMinutes(it) },
            timings.Isha?.let { "Isha" to parseMinutes(it) },
        ).mapNotNull { (name, start) ->
            start?.let { PrayerWindow(name = name, startMinuteOfDay = it, endMinuteOfDay = it + 20) }
        }
        return entries.ifEmpty { defaultBangladeshWindows() }
    }

    fun defaultBangladeshWindows(): List<PrayerWindow> = listOf(
        PrayerWindow("Fajr", 5 * 60, 5 * 60 + 20),
        PrayerWindow("Dhuhr", 12 * 60 + 15, 12 * 60 + 35),
        PrayerWindow("Asr", 15 * 60 + 45, 16 * 60 + 5),
        PrayerWindow("Maghrib", 18 * 60, 18 * 60 + 20),
        PrayerWindow("Isha", 19 * 60 + 30, 19 * 60 + 50),
    )

    private fun parseMinutes(raw: String): Int? {
        val hhmm = raw.trim().substringBefore(" ").split(":")
        if (hhmm.size < 2) return null
        val h = hhmm[0].toIntOrNull() ?: return null
        val m = hhmm[1].toIntOrNull() ?: return null
        return h * 60 + m
    }
}
