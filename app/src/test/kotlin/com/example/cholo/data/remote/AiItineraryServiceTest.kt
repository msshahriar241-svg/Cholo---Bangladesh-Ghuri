package com.example.cholo.data.remote

import com.example.cholo.core.network.NetworkModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiItineraryServiceTest {

    @Test
    fun offlineItinerary_generatesExpectedDaysAndRainGear() {
        val service = AiItineraryService(groqApiKey = "", geminiApiKey = "")
        val result = service.generateCuratedOfflineItinerary(
            destination = "Sylhet",
            days = 3,
            budgetBdt = 12000,
            styles = setOf("Nature"),
            needsRainGear = true,
        )

        assertEquals("Sylhet", result.destination)
        assertEquals(6, result.activities.size)
        assertTrue(result.totalEstimatedBdt <= 12000)
        assertTrue(result.packingItems.any { it.category == "Weather" })
    }

    @Test
    fun geminiEditResponse_parsesStructuredJsonCleanly() {
        val json = """
            {
              "summary": "Added tea garden visit",
              "edits": [
                {
                  "action": "add",
                  "activityId": null,
                  "dayNumber": 1,
                  "title": "Malnicherra Tea Estate",
                  "locationName": "Sylhet",
                  "startMinuteOfDay": 540,
                  "endMinuteOfDay": 660,
                  "latitude": 24.91,
                  "longitude": 91.87,
                  "isPrayerSensitive": true
                }
              ]
            }
        """.trimIndent()

        val parsed = NetworkModule.json.decodeFromString<AiEditResponse>(json)
        assertEquals("Added tea garden visit", parsed.summary)
        assertEquals(1, parsed.edits.size)
        assertEquals("add", parsed.edits.first().action)
        assertEquals("Malnicherra Tea Estate", parsed.edits.first().title)
    }
}
