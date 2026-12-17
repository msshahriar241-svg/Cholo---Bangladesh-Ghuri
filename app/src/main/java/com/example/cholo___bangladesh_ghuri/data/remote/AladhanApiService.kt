package com.example.cholo___bangladesh_ghuri.data.remote

import com.example.cholo___bangladesh_ghuri.domain.model.PrayerWindow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.json.JSONObject
import retrofit2.http.GET
import retrofit2.http.Query
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@Serializable
data class AladhanApiResponse(
    val code: Int? = null,
    val status: String? = null,
    val data: AladhanData? = null
)

@Serializable
data class AladhanData(
    val timings: AladhanTimings? = null
)

@Serializable
data class AladhanTimings(
    @SerialName("Fajr") val Fajr: String = "05:05",
    @SerialName("Dhuhr") val Dhuhr: String = "12:08",
    @SerialName("Asr") val Asr: String = "16:15",
    @SerialName("Maghrib") val Maghrib: String = "17:42",
    @SerialName("Isha") val Isha: String = "19:00"
)

interface AladhanApiService {
    @GET("v1/timingsByCity")
    suspend fun getTimingsByCity(
        @Query("city") city: String,
        @Query("country") country: String = "Bangladesh",
        @Query("method") method: Int = 1
    ): AladhanApiResponse
}

object AladhanClient {
    fun timings(city: String): AladhanTimings? = runCatching {
        val q = URLEncoder.encode(city, "UTF-8")
        val c = URL("https://api.aladhan.com/v1/timingsByCity?city=$q&country=Bangladesh&method=1")
            .openConnection() as HttpURLConnection
        c.connectTimeout = 8000
        c.readTimeout = 8000
        val body = c.inputStream.bufferedReader().use { it.readText() }
        c.disconnect()
        val t = JSONObject(body).getJSONObject("data").getJSONObject("timings")
        AladhanTimings(
            t.getString("Fajr"), t.getString("Dhuhr"), t.getString("Asr"),
            t.getString("Maghrib"), t.getString("Isha")
        )
    }.getOrNull()
}

object AladhanPrayerHelper {
    fun toPrayerWindows(t: AladhanTimings): List<PrayerWindow> = listOf(
        win("Fajr", t.Fajr, 20),
        win("Dhuhr", t.Dhuhr, 25),
        win("Asr", t.Asr, 20),
        win("Maghrib", t.Maghrib, 20),
        win("Isha", t.Isha, 25)
    )

    fun defaultBangladeshWindows(): List<PrayerWindow> = toPrayerWindows(AladhanTimings())

    private fun win(name: String, hhmm: String, dur: Int): PrayerWindow {
        val p = hhmm.substringBefore(" ").trim().split(":")
        val h = p.getOrNull(0)?.toIntOrNull() ?: 12
        val m = p.getOrNull(1)?.toIntOrNull() ?: 0
        val s = (h * 60 + m).coerceIn(0, 1439)
        return PrayerWindow(name, s, (s + dur).coerceAtMost(1439))
    }
}
