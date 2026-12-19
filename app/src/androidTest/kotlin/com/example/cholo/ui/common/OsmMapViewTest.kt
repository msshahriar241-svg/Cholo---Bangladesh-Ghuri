package com.example.cholo.ui.common

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class OsmMapViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun osmMapView_whenPinsEmpty_displaysFallbackMessage() {
        val fallback = "Map preview unavailable for Sylhet"
        composeTestRule.setContent {
            OsmMapView(
                pins = emptyList(),
                centerLat = 24.8949,
                centerLon = 91.8687,
                emptyFallbackMessage = fallback,
            )
        }

        composeTestRule.onNodeWithText(fallback).assertIsDisplayed()
    }
}
