package com.example.cholo.ui.saved

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cholo.core.security.SessionManager
import com.example.cholo.data.local.CholoDatabaseProvider
import com.example.cholo.data.local.SavedPlaceEntity
import com.example.cholo.data.local.TripEntity
import com.example.cholo.util.PosterExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SavedTab { TRIPS, PLACES }

data class SavedUiState(
    val language: String = SessionManager.LANG_EN,
    val selectedTab: SavedTab = SavedTab.TRIPS,
    val savedTrips: List<TripEntity> = emptyList(),
    val bookmarkedPlaces: List<SavedPlaceEntity> = emptyList(),
    val selectedPosterTrip: TripEntity? = null,
    val selectedPhotoUris: List<Uri> = emptyList(),
    val posterSaveMessage: String? = null,
)

class SavedViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CholoDatabaseProvider.getDatabase(application)
    private val sessionManager = SessionManager(application)

    private val _uiState = MutableStateFlow(
        SavedUiState(language = sessionManager.getLanguage()),
    )
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.languageFlow.collect { lang ->
                _uiState.update { it.copy(language = lang) }
            }
        }

        viewModelScope.launch {
            db.tripDao().observeAllTrips().collect { trips ->
                _uiState.update { state ->
                    state.copy(
                        savedTrips = trips,
                        selectedPosterTrip = state.selectedPosterTrip?.let { current ->
                            trips.find { it.id == current.id } ?: trips.firstOrNull()
                        } ?: trips.firstOrNull(),
                    )
                }
            }
        }

        viewModelScope.launch {
            db.savedPlaceDao().observeAllSavedPlaces().collect { places ->
                if (places.isEmpty()) {
                    seedDefaultPlaces()
                } else {
                    _uiState.update { it.copy(bookmarkedPlaces = places) }
                }
            }
        }
    }

    private suspend fun seedDefaultPlaces() {
        val defaults = listOf(
            SavedPlaceEntity(
                name = "Ratargul Swamp Forest",
                district = "Sylhet",
                latitude = 25.0028,
                longitude = 91.9239,
                category = "Nature",
                notes = "Freshwater swamp forest, best visited by wooden boat.",
            ),
            SavedPlaceEntity(
                name = "Lawachara National Park",
                district = "Sreemangal",
                latitude = 24.3316,
                longitude = 91.7897,
                category = "Rainforest",
                notes = "Home to Hoolock gibbons and scenic canopy trails.",
            ),
            SavedPlaceEntity(
                name = "Nilgiri Hilltop",
                district = "Bandarban",
                latitude = 21.9114,
                longitude = 92.3236,
                category = "Hills",
                notes = "Cloud-level sunrise views over the Chittagong Hill Tracts.",
            ),
        )
        defaults.forEach { db.savedPlaceDao().insertPlace(it) }
    }

    fun selectTab(tab: SavedTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun deleteTrip(trip: TripEntity) {
        viewModelScope.launch {
            db.tripDao().deleteTrip(trip)
        }
    }

    fun deletePlace(place: SavedPlaceEntity) {
        viewModelScope.launch {
            db.savedPlaceDao().deletePlace(place)
        }
    }

    fun selectPosterTrip(trip: TripEntity) {
        _uiState.update { it.copy(selectedPosterTrip = trip) }
    }

    fun setPosterPhotos(uris: List<Uri>) {
        _uiState.update { it.copy(selectedPhotoUris = uris.take(4), posterSaveMessage = null) }
    }

    fun extractBudgetLabel(trip: TripEntity?): String {
        val notes = trip?.notes.orEmpty()
        val estRegex = Regex("""Est:\s*(৳[\d,]+)""")
        val match = estRegex.find(notes)?.groupValues?.getOrNull(1)
        return if (match != null) "$match est." else "৳14,500 est."
    }

    fun savePosterToGallery() {
        val trip = _uiState.value.selectedPosterTrip
        val tripTitle = trip?.title ?: "Cholo Bangladesh Trip"
        val destination = trip?.destination ?: "Bangladesh"
        val days = if (trip != null) {
            (trip.endDateEpochDay - trip.startDateEpochDay + 1).toInt().coerceIn(1, 7)
        } else {
            4
        }
        val budgetLabel = extractBudgetLabel(trip)
        val photos = _uiState.value.selectedPhotoUris

        viewModelScope.launch(Dispatchers.IO) {
            val result = PosterExporter.exportPoster(
                context = getApplication(),
                tripTitle = tripTitle,
                destination = destination,
                days = days,
                budgetLabel = budgetLabel,
                photoUris = photos,
            )
            _uiState.update {
                it.copy(
                    posterSaveMessage = result.fold(
                        onSuccess = { "Saved 1080x1440 poster for \"$tripTitle\" to Pictures/Cholo." },
                        onFailure = { err -> "Could not save poster: ${err.message}" },
                    ),
                )
            }
        }
    }

    fun clearPosterMessage() {
        _uiState.update { it.copy(posterSaveMessage = null) }
    }
}
