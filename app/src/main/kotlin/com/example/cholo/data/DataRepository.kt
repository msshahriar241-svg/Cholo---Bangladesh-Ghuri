package com.example.cholo.data

import android.content.Context
import com.example.cholo.core.network.NetworkModule
import com.example.cholo.core.security.SessionManager
import com.example.cholo.data.local.ActivityItemEntity
import com.example.cholo.data.local.CholoDatabaseProvider
import com.example.cholo.data.local.PackingItemEntity
import com.example.cholo.data.local.TripEntity
import com.example.cholo.data.remote.AiItineraryService
import com.example.cholo.data.remote.AladhanApiService
import com.example.cholo.data.remote.AladhanPrayerHelper
import com.example.cholo.data.remote.BangladeshCoordinates
import com.example.cholo.data.remote.OpenMeteoApiService
import com.example.cholo.data.remote.OverpassApiService
import com.example.cholo.data.remote.WeatherSummary
import com.example.cholo.domain.model.PrayerWindow
import com.example.cholo.domain.model.TimelineActivity
import com.example.cholo.domain.model.validatePrayerAndTimeConflicts
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDate

data class GeneratedTripResult(
    val tripId: Long,
    val weatherSummary: WeatherSummary,
    val conflictCount: Int,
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
    private val aladhanApi = NetworkModule.createRetrofit("https://api.aladhan.com/")
        .create(AladhanApiService::class.java)
    private val openMeteoApi = NetworkModule.createRetrofit("https://api.open-meteo.com/")
        .create(OpenMeteoApiService::class.java)
    private val overpassApi = OverpassApiService()
    private val aiService = AiItineraryService()
    private val sessionManager = context?.let { SessionManager(it) }

    override suspend fun fetchPrayerWindows(city: String): List<PrayerWindow> {
        return runCatching {
            val response = aladhanApi.getTimingsByCity(city = city, country = "Bangladesh", method = 1)
            val timings = response.data?.timings
            if (timings != null) {
                AladhanPrayerHelper.toPrayerWindows(timings)
            } else {
                AladhanPrayerHelper.defaultBangladeshWindows()
            }
        }.getOrElse {
            AladhanPrayerHelper.defaultBangladeshWindows()
        }
    }

    override suspend fun fetchWeatherSummary(destination: String): WeatherSummary {
        val (lat, lon) = BangladeshCoordinates.forDestination(destination)
        return runCatching {
            val response = openMeteoApi.getForecast(latitude = lat, longitude = lon)
            val temp = response.currentWeather?.temperature?.toInt() ?: 28
            val code = response.currentWeather?.weatherCode ?: 0
            val precip = response.daily?.precipitationProbabilityMax?.firstOrNull() ?: 15
            WeatherSummary(
                temperatureC = temp,
                conditionLabel = BangladeshCoordinates.conditionLabelForCode(code),
                precipitationProbability = precip,
                needsRainGear = precip >= 45 || code in 51..99,
            )
        }.getOrElse {
            WeatherSummary(
                temperatureC = 28,
                conditionLabel = "Sunny",
                precipitationProbability = 15,
                needsRainGear = false,
            )
        }
    }

    override suspend fun generateAndSaveTrip(
        destination: String,
        days: Int,
        budgetBdt: Int,
        styles: Set<String>,
    ): GeneratedTripResult {
        val prayerWindows = fetchPrayerWindows(destination)
        val weather = fetchWeatherSummary(destination)
        val (lat, lon) = BangladeshCoordinates.forDestination(destination)
        val nearbySpots = overpassApi.fetchNearbyFoodAndMosques(destination, lat, lon)
        val language = sessionManager?.getLanguage() ?: SessionManager.LANG_EN
        val generated = aiService.generateItinerary(
            destination = destination,
            days = days,
            budgetBdt = budgetBdt,
            styles = styles,
            needsRainGear = weather.needsRainGear,
            nearbySpots = nearbySpots,
            language = language,
        )

        val timelineActivities = generated.activities.mapIndexed { idx, item ->
            TimelineActivity(
                id = idx.toLong() + 1L,
                title = item.title,
                dayNumber = item.dayNumber,
                startMinuteOfDay = item.startMinuteOfDay,
                endMinuteOfDay = item.endMinuteOfDay,
                isPrayerSensitive = item.isPrayerSensitive,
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

        generated.activities.forEach { act ->
            database.activityItemDao().insertActivity(
                ActivityItemEntity(
                    tripId = tripId,
                    dayNumber = act.dayNumber,
                    title = act.title,
                    locationName = act.locationName,
                    startMinuteOfDay = act.startMinuteOfDay,
                    endMinuteOfDay = act.endMinuteOfDay,
                    isPrayerSensitive = act.isPrayerSensitive,
                    costBdt = act.estimatedCostBdt.coerceAtLeast(0),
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
}
