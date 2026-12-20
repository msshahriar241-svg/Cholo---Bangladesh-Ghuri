package com.example.cholo___bangladesh_ghuri.data

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.cholo___bangladesh_ghuri.data.ai.TripAi
import com.example.cholo___bangladesh_ghuri.data.local.ActivityItemEntity
import com.example.cholo___bangladesh_ghuri.data.local.CholoDatabaseProvider
import com.example.cholo___bangladesh_ghuri.data.local.PackingItemEntity
import com.example.cholo___bangladesh_ghuri.data.local.TripEntity
import com.example.cholo___bangladesh_ghuri.data.remote.AiItineraryService
import com.example.cholo___bangladesh_ghuri.data.remote.AladhanClient
import com.example.cholo___bangladesh_ghuri.data.remote.AladhanPrayerHelper
import com.example.cholo___bangladesh_ghuri.data.remote.BangladeshCoordinates
import com.example.cholo___bangladesh_ghuri.data.remote.OpenMeteoClient
import com.example.cholo___bangladesh_ghuri.data.remote.Place
import com.example.cholo___bangladesh_ghuri.data.remote.PlaceFinder
import com.example.cholo___bangladesh_ghuri.data.remote.WeatherSummary
import com.example.cholo___bangladesh_ghuri.domain.model.PrayerWindow
import com.example.cholo___bangladesh_ghuri.domain.model.TimelineActivity
import com.example.cholo___bangladesh_ghuri.domain.model.validatePrayerAndTimeConflicts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

data class GeneratedTripResult(
    val tripId: Long,
    val weatherSummary: WeatherSummary,
    val conflictCount: Int,
)

data class Act(
    val day: Int,
    val title: String,
    val place: String,
    val start: Int,
    val end: Int,
    val prayer: Boolean,
    val lat: Double? = null,
    val lon: Double? = null,
)

interface DataRepository {
    val data: Flow<List<String>>
    suspend fun fetchPrayerWindows(city: String): List<PrayerWindow>
    suspend fun fetchWeatherSummary(destination: String): WeatherSummary
    suspend fun generateAndSaveTrip(
        destination: String,
        days: Int,
        budgetBdt: Int,
        styles: Set<String>,
    ): GeneratedTripResult
}

class DefaultDataRepository(context: Context? = null) : DataRepository {
    override val data: Flow<List<String>> = flow { emit(listOf("Android")) }

    private val db = context?.let { CholoDatabaseProvider.getDatabase(it) }
    private val aiService = AiItineraryService()

    override suspend fun fetchPrayerWindows(city: String): List<PrayerWindow> {
        return withContext(Dispatchers.IO) {
            try {
                val timings = AladhanClient.fetchTimingsByCity(
                    city = city,
                    country = "Bangladesh",
                    method = 1,
                )
                if (timings != null) {
                    AladhanPrayerHelper.toPrayerWindows(timings)
                } else {
                    AladhanPrayerHelper.defaultBangladeshWindows()
                }
            } catch (error: Exception) {
                Log.e("Cholo", "fetchPrayerWindows failed for $city", error)
                AladhanPrayerHelper.defaultBangladeshWindows()
            }
        }
    }

    override suspend fun fetchWeatherSummary(destination: String): WeatherSummary {
        val (lat, lon) = BangladeshCoordinates.forDestination(destination)
        return withContext(Dispatchers.IO) {
            try {
                OpenMeteoClient.fetchWeatherSummary(
                    destination = destination,
                    latitude = lat,
                    longitude = lon,
                )
            } catch (error: Exception) {
                Log.e("Cholo", "fetchWeatherSummary failed for $destination", error)
                WeatherSummary(
                    temperatureC = 28,
                    conditionLabel = "Sunny",
                    precipitationProbability = 15,
                    needsRainGear = false,
                )
            }
        }
    }

    private fun isFixed(t: String): Boolean {
        val s = t.lowercase()
        return listOf("prayer", "lunch", "dinner", "breakfast", "platter", "bhuna").any { it in s }
    }

    private fun fixedBlocks(w: List<PrayerWindow>): List<Triple<String, Int, Int>> {
        fun slot(k: String, ds: Int, de: Int): Pair<Int, Int> {
            for (x in w) {
                val (n, s, e) = x
                if (n.contains(k, true)) return s to minOf(e, s + 30)
            }
            return ds to de
        }
        val dh = slot("dhuhr", 728, 753)
        val asr = slot("asr", 975, 995)
        val ls = maxOf(dh.second + 20, 13 * 60)
        return listOf(
            Triple("Local Breakfast", 8 * 60, 8 * 60 + 45),
            Triple("Dhuhr Prayer Break", dh.first, dh.second),
            Triple("Local Lunch Break", ls, ls + 60),
            Triple("Asr Prayer Break", asr.first, asr.second),
            Triple("Local Dinner", 19 * 60 + 30, 20 * 60 + 30),
        ).sortedBy { it.second }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun generateAndSaveTrip(
        destination: String,
        days: Int,
        budgetBdt: Int,
        styles: Set<String>,
    ): GeneratedTripResult {
        val prayerWindows = fetchPrayerWindows(destination)
        val weather = fetchWeatherSummary(destination)
        val generated = aiService.generateCuratedOfflineItinerary(
            destination = destination,
            days = days,
            budgetBdt = budgetBdt,
            styles = styles,
            needsRainGear = weather.needsRainGear,
        )

        val fx = fixedBlocks(prayerWindows)
        val busy = fx.joinToString {
            "${it.first} %02d:%02d-%02d:%02d".format(it.second / 60, it.second % 60, it.third / 60, it.third % 60)
        }
        var found: List<Place> = emptyList()
        val aiPlan = withTimeoutOrNull(75_000.milliseconds) {
            try {
                found = withContext(Dispatchers.IO) { PlaceFinder.sights(destination) }
                if (found.size >= 3) {
                    val styleText = styles.joinToString().ifBlank { "General" }
                    TripAi.plan(
                        dest = destination,
                        days = days,
                        budget = budgetBdt.toString(),
                        style = styleText,
                        interests = styleText,
                        places = found.map { it.name },
                        busy = busy,
                    )
                } else null
            } catch (error: Exception) {
                Log.e("Cholo", "AI plan failed for $destination", error)
                null
            }
        }

        val base = aiPlan?.days?.flatMap { dayPlan ->
            dayPlan.stops.mapNotNull { stop ->
                val startMinutes = parseClockToMinutes(stop.time) ?: return@mapNotNull null
                val p = found.firstOrNull { it.name.equals(stop.title, true) }
                Act(
                    day = dayPlan.day,
                    title = stop.title,
                    place = if (stop.type == "sight") stop.title else destination,
                    start = startMinutes,
                    end = startMinutes + stop.minutes.coerceAtLeast(15),
                    prayer = stop.type == "sight",
                    lat = p?.lat,
                    lon = p?.lon,
                )
            }
        }?.takeIf { it.isNotEmpty() } ?: generated.activities.map { item ->
            Act(
                day = item.dayNumber,
                title = item.title,
                place = item.locationName,
                start = item.startMinuteOfDay,
                end = item.endMinuteOfDay,
                prayer = item.isPrayerSensitive,
            )
        }

        val acts = (1..days).flatMap { d ->
            val keep = base.filter { it.day == d && !isFixed(it.title) && fx.none { f -> it.start < f.third && it.end > f.second } }
            (keep + fx.map { Act(d, it.first, destination, it.second, it.third, false) }).sortedBy { it.start }
        }

        val timelineActivities = acts.mapIndexed { idx, act ->
            TimelineActivity(
                id = idx.toLong() + 1L,
                title = act.title,
                dayNumber = act.day,
                startMinuteOfDay = act.start,
                endMinuteOfDay = act.end,
                isPrayerSensitive = act.prayer,
            )
        }
        val conflicts = validatePrayerAndTimeConflicts(timelineActivities, prayerWindows)

        val database = db ?: return GeneratedTripResult(
            tripId = 0L,
            weatherSummary = weather,
            conflictCount = conflicts.size,
        )

        val startEpoch = LocalDate.now().toEpochDay()
        val endEpoch = startEpoch + (days - 1).coerceAtLeast(0)
        val tripId = database.tripDao().insertTrip(
            TripEntity(
                title = generated.title,
                destination = generated.destination,
                startDateEpochDay = startEpoch,
                endDateEpochDay = endEpoch,
                notes = "Est: ৳${generated.totalEstimatedBdt} / Budget: ৳$budgetBdt • ${weather.badgeText}",
            ),
        )

        acts.forEach { act ->
            database.activityItemDao().insertActivity(
                ActivityItemEntity(
                    tripId = tripId,
                    dayNumber = act.day,
                    title = act.title,
                    locationName = act.place,
                    startMinuteOfDay = act.start,
                    endMinuteOfDay = act.end,
                    isPrayerSensitive = act.prayer,
                    latitude = act.lat,
                    longitude = act.lon,
                ),
            )
        }

        generated.packingItems.forEach { pack ->
            database.packingItemDao().insertPackingItem(
                PackingItemEntity(
                    tripId = tripId,
                    name = pack.name,
                    category = pack.category,
                    isPacked = false,
                ),
            )
        }

        return GeneratedTripResult(
            tripId = tripId,
            weatherSummary = weather,
            conflictCount = conflicts.size,
        )
    }

    private fun parseClockToMinutes(time: String): Int? {
        val parts = time.trim().split(":")
        if (parts.size != 2) return null
        val hours = parts[0].toIntOrNull() ?: return null
        val minutes = parts[1].toIntOrNull() ?: return null
        if (hours !in 0..23 || minutes !in 0..59) return null
        return hours * 60 + minutes
    }
}