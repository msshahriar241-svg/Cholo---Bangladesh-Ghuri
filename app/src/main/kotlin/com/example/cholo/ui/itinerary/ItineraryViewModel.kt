package com.example.cholo.ui.itinerary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.core.security.SessionManager
import com.example.cholo.data.DefaultDataRepository
import com.example.cholo.data.local.ActivityItemEntity
import com.example.cholo.data.local.CholoDatabaseProvider
import com.example.cholo.data.local.PackingItemEntity
import com.example.cholo.data.local.TripEntity
import com.example.cholo.domain.model.TimelineActivity
import com.example.cholo.domain.model.validatePrayerAndTimeConflicts
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ItineraryViewMode { TIMELINE, MAP }

data class ItineraryUiState(
    val language: String = SessionManager.LANG_EN,
    val trip: TripEntity? = null,
    val selectedDay: Int = 1,
    val totalDays: Int = 4,
    val viewMode: ItineraryViewMode = ItineraryViewMode.TIMELINE,
    val activities: List<ActivityItemEntity> = emptyList(),
    val packingItems: List<PackingItemEntity> = emptyList(),
    val estimatedCostBdt: Int = 14200,
    val budgetBdt: Int = 15000,
    val weatherLabel: String = "28°C Sunny",
    val prayerConflictStatus: String = "0 Prayer Conflicts",
    val aiPrompt: String = "",
    val aiStatusMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ItineraryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CholoDatabaseProvider.getDatabase(application)
    private val repository = DefaultDataRepository(application)
    private val sessionManager = SessionManager(application)
    private val selectedTripId = MutableStateFlow<Long?>(null)

    private val _uiState = MutableStateFlow(
        ItineraryUiState(language = sessionManager.getLanguage()),
    )
    val uiState: StateFlow<ItineraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.languageFlow.collect { lang ->
                _uiState.update { it.copy(language = lang) }
            }
        }

        viewModelScope.launch {
            db.tripDao().observeAllTrips().collect { trips ->
                val activeTrip = trips.lastOrNull()
                if (activeTrip != null) {
                    selectedTripId.value = activeTrip.id
                    val days = (activeTrip.endDateEpochDay - activeTrip.startDateEpochDay + 1)
                        .toInt()
                        .coerceIn(1, 7)
                    val (est, budget, weather) = parseTripNotes(activeTrip.notes)
                    _uiState.update {
                        it.copy(
                            trip = activeTrip,
                            totalDays = days,
                            selectedDay = it.selectedDay.coerceIn(1, days),
                            estimatedCostBdt = est,
                            budgetBdt = budget,
                            weatherLabel = weather,
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            selectedTripId.flatMapLatest { id ->
                if (id == null) flowOf(emptyList()) else db.activityItemDao().observeActivitiesForTrip(id)
            }.collect { items ->
                _uiState.update { it.copy(activities = items) }
            }
        }

        viewModelScope.launch {
            selectedTripId.flatMapLatest { id ->
                if (id == null) flowOf(emptyList()) else db.packingItemDao().observePackingItemsForTrip(id)
            }.collect { items ->
                _uiState.update { it.copy(packingItems = items) }
            }
        }
    }

    fun selectDay(day: Int) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun setViewMode(mode: ItineraryViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun onAiPromptChange(prompt: String) {
        _uiState.update { it.copy(aiPrompt = prompt) }
    }

    fun clearAiStatusMessage() {
        _uiState.update { it.copy(aiStatusMessage = null) }
    }

    fun refineDayWithPrompt(day: Int, prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return
        val trip = _uiState.value.trip
        val tripId = selectedTripId.value ?: return
        val destination = trip?.destination ?: "Bangladesh"
        val lang = _uiState.value.language

        val (activityTitle, locationLabel, addedCost, startMin, endMin) = buildRefinedActivity(
            destination = destination,
            prompt = trimmed,
            lang = lang,
        )

        viewModelScope.launch {
            val newEntity = ActivityItemEntity(
                tripId = tripId,
                dayNumber = day,
                title = activityTitle,
                locationName = locationLabel,
                startMinuteOfDay = startMin,
                endMinuteOfDay = endMin,
                isPrayerSensitive = true,
            )
            val insertedId = db.activityItemDao().insertActivity(newEntity)

            val updatedActivities = _uiState.value.activities + newEntity.copy(id = insertedId)
            val prayerWindows = repository.fetchPrayerWindows(destination)
            val timeline = updatedActivities.map {
                TimelineActivity(
                    id = it.id,
                    title = it.title,
                    dayNumber = it.dayNumber,
                    startMinuteOfDay = it.startMinuteOfDay,
                    endMinuteOfDay = it.endMinuteOfDay,
                    isPrayerSensitive = it.isPrayerSensitive,
                )
            }
            val conflicts = validatePrayerAndTimeConflicts(timeline, prayerWindows)
            val updatedCost = _uiState.value.estimatedCostBdt + addedCost

            if (trip != null) {
                val updatedNotes = "Est: ৳$updatedCost / Budget: ৳${_uiState.value.budgetBdt} • ${_uiState.value.weatherLabel}"
                db.tripDao().updateTrip(trip.copy(notes = updatedNotes))
            }

            val conflictText = if (CholoStrings.isBn(lang)) {
                "${conflicts.size}টি নামাজ সংঘাত"
            } else {
                "${conflicts.size} Prayer Conflicts"
            }
            val confirmMsg = if (CholoStrings.isBn(lang)) {
                "দিন $day-এ \"$activityTitle\" যোগ করা হয়েছে"
            } else {
                "Added \"$activityTitle\" to Day $day"
            }

            _uiState.update {
                it.copy(
                    aiPrompt = "",
                    estimatedCostBdt = updatedCost,
                    prayerConflictStatus = conflictText,
                    aiStatusMessage = confirmMsg,
                )
            }
        }
    }

    fun togglePackingItem(item: PackingItemEntity) {
        viewModelScope.launch {
            db.packingItemDao().updatePackingItem(item.copy(isPacked = !item.isPacked))
        }
    }

    fun addPackingItem(name: String, category: String = "Custom") {
        val tripId = selectedTripId.value ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            db.packingItemDao().insertPackingItem(
                PackingItemEntity(
                    tripId = tripId,
                    name = name.trim(),
                    category = category,
                    isPacked = false,
                ),
            )
        }
    }

    fun deletePackingItem(item: PackingItemEntity) {
        viewModelScope.launch {
            db.packingItemDao().deletePackingItem(item)
        }
    }

    private data class RefinedStop(
        val title: String,
        val location: String,
        val costBdt: Int,
        val startMin: Int,
        val endMin: Int,
    )

    private fun buildRefinedActivity(
        destination: String,
        prompt: String,
        lang: String,
    ): RefinedStop {
        val p = prompt.lowercase()
        val isBn = CholoStrings.isBn(lang)
        return when {
            "food" in p || "lunch" in p || "dinner" in p || "eat" in p || "খাবার" in p -> RefinedStop(
                title = if (isBn) "$destination-এর ঐতিহ্যবাহী খাবার ও ভর্তা" else "$destination Local Platter & Bhuna",
                location = "$destination Old Bazaar",
                costBdt = 550,
                startMin = 13 * 60 + 15,
                endMin = 14 * 60 + 15,
            )
            "tea" in p || "coffee" in p || "চা" in p -> RefinedStop(
                title = if (isBn) "বিকেলের চা ও স্থানীয় নাশতা" else "$destination Tea & Pitha Break",
                location = "$destination Tea Corner",
                costBdt = 250,
                startMin = 16 * 60 + 45,
                endMin = 17 * 60 + 30,
            )
            "indoor" in p || "museum" in p || "ইনডোর" in p -> RefinedStop(
                title = if (isBn) "$destination জাদুঘর ও ইনডোর গ্যালারি" else "$destination Heritage Museum Visit",
                location = "$destination Cultural Center",
                costBdt = 400,
                startMin = 15 * 60,
                endMin = 16 * 60,
            )
            "sunset" in p || "evening" in p || "সূর্যাস্ত" in p -> RefinedStop(
                title = if (isBn) "$destination সূর্যাস্ত ও নদীর পাড়ে হাঁটা" else "$destination Sunset Riverside Walk",
                location = "$destination Riverfront",
                costBdt = 300,
                startMin = 17 * 60 + 15,
                endMin = 18 * 60 + 15,
            )
            else -> RefinedStop(
                title = "$prompt — $destination",
                location = "$destination Center",
                costBdt = 500,
                startMin = 15 * 60 + 10,
                endMin = 16 * 60 + 5,
            )
        }
    }

    private fun parseTripNotes(notes: String): Triple<Int, Int, String> {
        val estRegex = Regex("""Est:\s*৳(\d+)""")
        val budgetRegex = Regex("""Budget:\s*৳(\d+)""")
        val est = estRegex.find(notes)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 14200
        val budget = budgetRegex.find(notes)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 15000
        val weather = notes.substringAfter("•", "").trim().ifBlank { "28°C Sunny" }
        return Triple(est, budget, weather)
    }
}
