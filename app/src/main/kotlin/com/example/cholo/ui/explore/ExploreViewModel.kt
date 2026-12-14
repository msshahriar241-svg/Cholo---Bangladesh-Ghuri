package com.example.cholo.ui.explore

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cholo.core.security.SessionManager
import com.example.cholo.data.DefaultDataRepository
import com.example.cholo.data.local.CholoDatabaseProvider
import com.example.cholo.ui.common.DestinationImageCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

data class PopularDestination(
    val id: String,
    val name: String,
    val district: String,
    val subtitle: String,
    val estimatedBudgetBdt: Int,
    val tag: String,
    val imageUrl: String,
)

data class ExploreUiState(
    val searchQuery: String = "",
    val selectedDestination: String = "Sylhet",
    val days: Int = 4,
    val budgetInput: String = "15000",
    val selectedStyles: Set<String> = setOf("Nature", "Foodie"),
    val isGenerating: Boolean = false,
    val popularDestinations: List<PopularDestination> = defaultDestinations(),
    val userName: String = "Guest Traveler",
    val userEmail: String = "guest@cholo.bd",
    val userInitials: String = "GT",
    val savedTripsCount: Int = 0,
    val language: String = SessionManager.LANG_EN,
    val cacheSizeLabel: String = "0.0 MB",
)

private fun defaultDestinations() = listOf(
    PopularDestination(
        id = "sylhet",
        name = "Sylhet",
        district = "Sylhet Division",
        subtitle = "Ratargul, Jaflong & tea hills",
        estimatedBudgetBdt = 14500,
        tag = "Nature",
        imageUrl = DestinationImageCatalog.imageUrlForDestination("Sylhet"),
    ),
    PopularDestination(
        id = "coxsbazar",
        name = "Cox's Bazar",
        district = "Chattogram",
        subtitle = "Longest sea beach & Marine Drive",
        estimatedBudgetBdt = 18000,
        tag = "Coastal",
        imageUrl = DestinationImageCatalog.imageUrlForDestination("Cox's Bazar"),
    ),
    PopularDestination(
        id = "sreemangal",
        name = "Sreemangal",
        district = "Moulvibazar",
        subtitle = "Tea capital & Lawachara forest",
        estimatedBudgetBdt = 11500,
        tag = "Eco",
        imageUrl = DestinationImageCatalog.imageUrlForDestination("Sreemangal"),
    ),
    PopularDestination(
        id = "bandarban",
        name = "Bandarban",
        district = "Hill Tracts",
        subtitle = "Nilgiri clouds & tribal trails",
        estimatedBudgetBdt = 16500,
        tag = "Hills",
        imageUrl = DestinationImageCatalog.imageUrlForDestination("Bandarban"),
    ),
    PopularDestination(
        id = "sajek",
        name = "Sajek",
        district = "Rangamati",
        subtitle = "Konglak cloud peak & valleys",
        estimatedBudgetBdt = 13500,
        tag = "Clouds",
        imageUrl = DestinationImageCatalog.imageUrlForDestination("Sajek"),
    ),
    PopularDestination(
        id = "kushtia",
        name = "Kushtia",
        district = "Khulna Division",
        subtitle = "Lalon Shah & Shilaidaha Kuthibari",
        estimatedBudgetBdt = 9500,
        tag = "Heritage",
        imageUrl = DestinationImageCatalog.imageUrlForDestination("Kushtia"),
    ),
)

class ExploreViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CholoDatabaseProvider.getDatabase(application)
    private val repository = DefaultDataRepository(application)
    private val sessionManager = SessionManager(application)

    private val _uiState = MutableStateFlow(
        buildInitialState(application),
    )
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            db.tripDao().observeAllTrips().collect { trips ->
                _uiState.update { it.copy(savedTripsCount = trips.size) }
            }
        }
        viewModelScope.launch {
            sessionManager.languageFlow.collect { lang ->
                _uiState.update { it.copy(language = lang) }
            }
        }
        refreshProfileAndCache()
    }

    private fun buildInitialState(application: Application): ExploreUiState {
        val email = sessionManager.getLoggedInEmail() ?: "guest@cholo.bd"
        val name = sessionManager.getLoggedInName() ?: "Guest Traveler"
        val initials = sessionManager.getLoggedInInitials()
            ?: SessionManager.computeInitials(name, email)
        return ExploreUiState(
            userName = name,
            userEmail = email,
            userInitials = initials,
            language = sessionManager.getLanguage(),
            cacheSizeLabel = formatCacheSize(application.cacheDir),
        )
    }

    fun refreshProfileAndCache() {
        val app = getApplication<Application>()
        val email = sessionManager.getLoggedInEmail() ?: "guest@cholo.bd"
        val name = sessionManager.getLoggedInName() ?: "Guest Traveler"
        val initials = sessionManager.getLoggedInInitials()
            ?: SessionManager.computeInitials(name, email)
        viewModelScope.launch(Dispatchers.IO) {
            val sizeLabel = formatCacheSize(app.cacheDir)
            _uiState.update {
                it.copy(
                    userName = name,
                    userEmail = email,
                    userInitials = initials,
                    cacheSizeLabel = sizeLabel,
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectDestination(name: String) {
        _uiState.update { it.copy(selectedDestination = name, searchQuery = name) }
    }

    fun incrementDays() {
        _uiState.update { it.copy(days = (it.days + 1).coerceAtMost(7)) }
    }

    fun decrementDays() {
        _uiState.update { it.copy(days = (it.days - 1).coerceAtLeast(1)) }
    }

    fun onBudgetChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(budgetInput = digitsOnly) }
    }

    fun toggleStyle(style: String) {
        _uiState.update { state ->
            val updated = state.selectedStyles.toMutableSet()
            if (updated.contains(style)) {
                if (updated.size > 1) updated.remove(style)
            } else {
                updated.add(style)
            }
            state.copy(selectedStyles = updated)
        }
    }

    fun setLanguage(lang: String) {
        sessionManager.setLanguage(lang)
    }

    fun clearOfflineCache() {
        val cacheDir = getApplication<Application>().cacheDir
        viewModelScope.launch(Dispatchers.IO) {
            cacheDir.listFiles()?.forEach { child ->
                child.deleteRecursively()
            }
            val updatedSize = formatCacheSize(cacheDir)
            _uiState.update { it.copy(cacheSizeLabel = updatedSize) }
        }
    }

    fun logOut(onLoggedOut: () -> Unit) {
        sessionManager.clearSession()
        onLoggedOut()
    }

    fun generateItinerary(onTripGenerated: (Long) -> Unit) {
        val state = _uiState.value
        val dest = state.searchQuery.ifBlank { state.selectedDestination }
        val budget = state.budgetInput.toIntOrNull() ?: 15000

        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true) }
            val result = repository.generateAndSaveTrip(
                destination = dest,
                days = state.days,
                budgetBdt = budget,
                styles = state.selectedStyles,
            )
            _uiState.update { it.copy(isGenerating = false) }
            onTripGenerated(result.tripId)
        }
    }

    private fun formatCacheSize(dir: File?): String {
        val bytes = dirSizeBytes(dir)
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }

    private fun dirSizeBytes(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { dirSizeBytes(it) } ?: 0L
    }
}
