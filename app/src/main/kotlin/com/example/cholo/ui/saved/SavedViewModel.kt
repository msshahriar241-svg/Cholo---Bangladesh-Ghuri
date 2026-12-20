package com.example.cholo.ui.saved

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.cholo.core.security.SessionManager
import com.example.cholo.data.local.SavedPlaceEntity
import com.example.cholo.data.local.TripEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class SavedTab {
    TRIPS,
    PLACES,
}

data class SavedUiState(
    val language: String = SessionManager.LANG_EN,
    val selectedTab: SavedTab = SavedTab.TRIPS,
    val savedTrips: List<TripEntity> = emptyList(),
    val bookmarkedPlaces: List<SavedPlaceEntity> = emptyList(),
    val selectedPosterTrip: TripEntity? = null,
    val selectedPhotoUris: List<Uri> = emptyList(),
    val isSavingPoster: Boolean = false,
    val posterSaveMessage: String? = null,
)

class SavedViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val _uiState = MutableStateFlow(SavedUiState(language = sessionManager.getLanguage()))
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    fun selectTab(tab: SavedTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setPosterPhotos(uris: List<Uri>) {
        _uiState.update { it.copy(selectedPhotoUris = uris) }
    }

    fun selectPosterTrip(trip: TripEntity) {
        _uiState.update { it.copy(selectedPosterTrip = trip) }
    }

    fun clearPosterMessage() {
        _uiState.update { it.copy(posterSaveMessage = null) }
    }

    fun deleteTrip(trip: TripEntity) {
        deleteTrip(trip.id)
    }

    fun deleteTrip(tripId: Long) {
        _uiState.update { state ->
            state.copy(savedTrips = state.savedTrips.filterNot { it.id == tripId })
        }
    }

    fun deletePlace(place: SavedPlaceEntity) {
        deletePlace(place.id)
    }

    fun deletePlace(placeId: Long) {
        _uiState.update { state ->
            state.copy(bookmarkedPlaces = state.bookmarkedPlaces.filterNot { it.id == placeId })
        }
    }

    fun savePosterToGallery(trip: TripEntity? = _uiState.value.selectedPosterTrip) {
        _uiState.update { it.copy(posterSaveMessage = "Saved") }
    }

    fun extractBudgetLabel(trip: TripEntity?): String {
        val notes = trip?.notes.orEmpty()
        return Regex("""৳[\d,]+""").find(notes)?.value ?: "৳—"
    }
}
