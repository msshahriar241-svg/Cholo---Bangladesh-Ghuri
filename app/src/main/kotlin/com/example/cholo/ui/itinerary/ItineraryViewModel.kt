package com.example.cholo.ui.itinerary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.core.network.NetworkModule
import com.example.cholo.core.security.SessionManager
import com.example.cholo.data.DefaultDataRepository
import com.example.cholo.data.local.ActivityItemEntity
import com.example.cholo.data.local.CholoDatabaseProvider
import com.example.cholo.data.local.PackingItemEntity
import com.example.cholo.data.local.TripEntity
import com.example.cholo.data.remote.AiItineraryService
import com.example.cholo.data.remote.GeneratedActivity
import com.example.cholo.domain.model.TimelineActivity
import com.example.cholo.domain.model.validatePrayerAndTimeConflicts
import kotlinx.serialization.encodeToString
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
    private val aiService = AiItineraryService()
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

    fun moveActivity(activityId: Long, moveUp: Boolean) {
        val currentDay = _uiState.value.selectedDay
        val dayList = _uiState.value.activities
            .filter { it.dayNumber == currentDay }
            .sortedBy { it.startMinuteOfDay }
        val idx = dayList.indexOfFirst { it.id == activityId }
        if (idx < 0) return
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in dayList.indices) return

        val first = dayList[idx]
        val second = dayList[targetIdx]
        viewModelScope.launch {
            db.activityItemDao().insertActivity(
                first.copy(
                    startMinuteOfDay = second.startMinuteOfDay,
                    endMinuteOfDay = second.endMinuteOfDay,
                ),
            )
            db.activityItemDao().insertActivity(
                second.copy(
                    startMinuteOfDay = first.startMinuteOfDay,
                    endMinuteOfDay = first.endMinuteOfDay,
                ),
            )
        }
    }

    fun refineDayWithPrompt(day: Int, prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return
        val trip = _uiState.value.trip
        val tripId = selectedTripId.value ?: return
        val destination = trip?.destination ?: "Bangladesh"
        val lang = _uiState.value.language

        viewModelScope.launch {
            val currentActivities = _uiState.value.activities
            val dayActivities = currentActivities.filter { it.dayNumber == day }
            val currentJson = NetworkModule.json.encodeToString(
                dayActivities.map {
                    GeneratedActivity(
                        dayNumber = it.dayNumber,
                        title = it.title,
                        locationName = it.locationName,
                        startMinuteOfDay = it.startMinuteOfDay,
                        endMinuteOfDay = it.endMinuteOfDay,
                        estimatedCostBdt = it.costBdt,
                        latitude = 0.0,
                        longitude = 0.0,
                        isPrayerSensitive = it.isPrayerSensitive,
                    )
                },
            )

            val result = aiService.refineItineraryWithGemini(
                destination = destination,
                day = day,
                userPrompt = trimmed,
                currentActivitiesJson = currentJson,
                language = lang,
            )

            val aiResponse = result.getOrElse { error ->
                val errorMsg = if (CholoStrings.isBn(lang)) {
                    "এআই আপডেট ব্যর্থ হয়েছে: ${error.localizedMessage ?: "আবার চেষ্টা করুন"}"
                } else {
                    "AI refinement failed: ${error.localizedMessage ?: "Please try again"}"
                }
                _uiState.update { it.copy(aiStatusMessage = errorMsg) }
                return@launch
            }

            dayActivities.forEach { db.activityItemDao().deleteActivity(it) }

            val newDayActivities = aiResponse.activities.map { item ->
                val entity = ActivityItemEntity(
                    tripId = tripId,
                    dayNumber = day,
                    title = item.title.ifBlank { "Activity" },
                    locationName = item.locationName.ifBlank { destination },
                    startMinuteOfDay = item.startMinuteOfDay,
                    endMinuteOfDay = item.endMinuteOfDay,
                    isPrayerSensitive = item.isPrayerSensitive,
                    costBdt = item.estimatedCostBdt.coerceAtLeast(0),
                )
                val insertedId = db.activityItemDao().insertActivity(entity)
                entity.copy(id = insertedId)
            }

            val updatedActivities = (currentActivities.filter { it.dayNumber != day } + newDayActivities)
                .sortedWith(compareBy({ it.dayNumber }, { it.startMinuteOfDay }))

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

            val summedCost = updatedActivities.sumOf { it.costBdt.coerceAtLeast(0) }
            val newTotalCost = if (summedCost > 0) summedCost else _uiState.value.estimatedCostBdt
            if (trip != null) {
                val updatedNotes = "Est: ৳$newTotalCost / Budget: ৳${_uiState.value.budgetBdt} • ${_uiState.value.weatherLabel}"
                db.tripDao().updateTrip(trip.copy(notes = updatedNotes))
            }

            val conflictText = if (CholoStrings.isBn(lang)) {
                "${conflicts.size}টি নামাজ সংঘাত"
            } else {
                "${conflicts.size} Prayer Conflicts"
            }
            val confirmMsg = aiResponse.changeSummary.takeIf { it.isNotBlank() }
                ?: if (CholoStrings.isBn(lang)) {
                    "দিন $day-এর সময়সূচি আপডেট করা হয়েছে"
                } else {
                    "Updated Day $day itinerary"
                }

            _uiState.update {
                it.copy(
                    activities = updatedActivities,
                    estimatedCostBdt = newTotalCost,
                    aiPrompt = "",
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
