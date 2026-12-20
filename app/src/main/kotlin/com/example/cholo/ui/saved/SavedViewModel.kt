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
    val trips: List<TripEntity> = emptyList(),
    val places: List<SavedPlaceEntity> = emptyList(),
    val posterPhotos: List<Uri> = emptyList(),
    val isSavingPoster: Boolean = false,
    val posterSavedMessage: String? = null,
)

class SavedViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val _uiState = MutableStateFlow(SavedUiState(language = sessionManager.getLanguage()))
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    fun selectTab(tab: SavedTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setPosterPhotos(uris: List<Uri>) {
        _uiState.update { it.copy(posterPhotos = uris) }
    }

    fun deleteTrip(trip: TripEntity) {
        _uiState.update { state -> state.copy(trips = state.trips.filterNot { it.id == trip.id }) }
    }

    fun deletePlace(place: SavedPlaceEntity) {
        _uiState.update { state -> state.copy(places = state.places.filterNot { it.id == place.id }) }
    }

    fun savePosterToGallery(trip: TripEntity?) {
        _uiState.update { it.copy(posterSavedMessage = "Saved") }
    }
}
