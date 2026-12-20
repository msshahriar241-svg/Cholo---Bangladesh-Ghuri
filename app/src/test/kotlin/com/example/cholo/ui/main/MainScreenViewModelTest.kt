package com.example.cholo.ui.main

import com.example.cholo.data.DataRepository
import com.example.cholo.data.GeneratedTripResult
import com.example.cholo.data.remote.WeatherSummary
import com.example.cholo.domain.model.PrayerWindow
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MainScreenViewModelTest {
  @Test
  fun uiState_initiallyLoading() = runTest {
    val viewModel = MainScreenViewModel(FakeMyModelRepository())
    assertEquals(viewModel.uiState.first(), MainScreenUiState.Loading)
  }

  @Test
  fun uiState_onItemSaved_isDisplayed() = runTest {
    val viewModel = MainScreenViewModel(FakeMyModelRepository())
    assertEquals(viewModel.uiState.first(), MainScreenUiState.Loading)
  }
}

private class FakeMyModelRepository : DataRepository {
  override val data: Flow<List<String>> = flow { emit(listOf("Sample")) }

  override suspend fun fetchPrayerWindows(city: String): List<PrayerWindow> = emptyList()

  override suspend fun fetchWeatherSummary(destination: String): WeatherSummary =
    WeatherSummary(
      temperatureC = 28,
      conditionLabel = "Sunny",
      precipitationProbability = 10,
      needsRainGear = false,
    )

  override suspend fun generateAndSaveTrip(
    destination: String,
    days: Int,
    budgetBdt: Int,
    styles: Set<String>,
  ): GeneratedTripResult =
    GeneratedTripResult(
      tripId = 1L,
      weatherSummary = WeatherSummary(
        temperatureC = 28,
        conditionLabel = "Sunny",
        precipitationProbability = 10,
        needsRainGear = false,
      ),
      conflictCount = 0,
    )
}
