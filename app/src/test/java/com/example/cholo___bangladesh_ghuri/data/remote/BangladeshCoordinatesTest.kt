package com.example.cholo___bangladesh_ghuri.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BangladeshCoordinatesTest {
    private val dhaka = 23.8103 to 90.4125

    private fun assertAt(dest: String, lat: Double, lon: Double) {
        val p = BangladeshCoordinates.forDestination(dest)
        assertEquals(lat, p.first, 0.0001)
        assertEquals(lon, p.second, 0.0001)
    }

    @Test fun sylhetCoordinates() = assertAt("Sylhet", 24.8949, 91.8687)

    @Test fun coxsBazarMatchesOnCox() = assertAt("Cox's Bazar", 21.4272, 92.0058)

    @Test fun bandarbanCoordinates() = assertAt("Bandarban", 22.1953, 92.2184)

    @Test fun sajekCoordinates() = assertAt("Sajek Valley", 23.3800, 92.2931)

    @Test fun kuakataCoordinates() = assertAt("Kuakata", 21.8133, 90.1209)

    @Test fun dhakaCoordinates() = assertAt("Dhaka", dhaka.first, dhaka.second)

    @Test fun matchingIgnoresCase() = assertAt("SYLHET", 24.8949, 91.8687)

    @Test fun matchingWorksInsideLongerText() = assertAt("Trip to Rangamati lake", 22.7324, 92.2985)

    @Test fun boguraAndBograGiveSamePlace() {
        assertEquals(
            BangladeshCoordinates.forDestination("Bogura"),
            BangladeshCoordinates.forDestination("Bogra"),
        )
    }

    @Test fun barishalAndBarisalGiveSamePlace() {
        assertEquals(
            BangladeshCoordinates.forDestination("Barishal"),
            BangladeshCoordinates.forDestination("Barisal"),
        )
    }

    @Test fun sundarbanUsesKhulnaCoordinates() {
        assertEquals(
            BangladeshCoordinates.forDestination("Khulna"),
            BangladeshCoordinates.forDestination("Sundarbans"),
        )
    }

    @Test fun unknownDestinationFallsBackToDhaka() {
        assertEquals(dhaka, BangladeshCoordinates.forDestination("Pabna"))
    }

    @Test fun emptyDestinationFallsBackToDhaka() {
        assertEquals(dhaka, BangladeshCoordinates.forDestination(""))
    }

    @Test fun allCoordinatesAreInsideBangladesh() {
        val names = listOf(
            "Sylhet", "Cox", "Sreemangal", "Bandarban", "Kushtia", "Rajshahi",
            "Rangamati", "Bogura", "Khulna", "Barishal", "Kuakata", "Sajek", "Dhaka",
        )
        names.forEach {
            val (lat, lon) = BangladeshCoordinates.forDestination(it)
            assertTrue("$it latitude", lat in 20.5..26.7)
            assertTrue("$it longitude", lon in 88.0..92.7)
        }
    }

    @Test fun clearCodeIsSunny() = assertEquals("Sunny", BangladeshCoordinates.conditionLabelForCode(0))

    @Test fun codesOneToThreeArePartlyCloudy() {
        listOf(1, 2, 3).forEach { assertEquals("Partly Cloudy", BangladeshCoordinates.conditionLabelForCode(it)) }
    }

    @Test fun fogCodes() {
        listOf(45, 48).forEach { assertEquals("Foggy", BangladeshCoordinates.conditionLabelForCode(it)) }
    }

    @Test fun drizzleCodes() {
        listOf(51, 55, 57).forEach { assertEquals("Drizzle", BangladeshCoordinates.conditionLabelForCode(it)) }
    }

    @Test fun rainCodes() {
        listOf(61, 65, 67).forEach { assertEquals("Rainy", BangladeshCoordinates.conditionLabelForCode(it)) }
    }

    @Test fun showerCodes() {
        listOf(80, 81, 82).forEach { assertEquals("Showers", BangladeshCoordinates.conditionLabelForCode(it)) }
    }

    @Test fun thunderstormCodes() {
        listOf(95, 96, 99).forEach { assertEquals("Thunderstorm", BangladeshCoordinates.conditionLabelForCode(it)) }
    }

    @Test fun otherCodesAreCloudy() {
        listOf(4, 58, 71, 100).forEach { assertEquals("Cloudy", BangladeshCoordinates.conditionLabelForCode(it)) }
    }

    @Test fun weatherBadgeTextFormat() {
        val w = WeatherSummary(28, "Sunny", 15, false)
        assertEquals("28°C Sunny", w.badgeText)
    }

    @Test fun weatherSummaryKeepsRainFlag() {
        assertTrue(WeatherSummary(24, "Rainy", 80, true).needsRainGear)
        assertFalse(WeatherSummary(30, "Sunny", 5, false).needsRainGear)
    }
}