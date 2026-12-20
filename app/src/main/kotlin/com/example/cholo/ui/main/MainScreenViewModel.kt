package com.example.cholo.ui.main

import androidx.lifecycle.ViewModel
import com.example.cholo.data.DataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface MainScreenUiState {
    data object Loading : MainScreenUiState
    data class Success(val data: List<String>) : MainScreenUiState
}

class MainScreenViewModel(
    private val repository: DataRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<MainScreenUiState>(MainScreenUiState.Loading)
    val uiState: StateFlow<MainScreenUiState> = _uiState.asStateFlow()
}
