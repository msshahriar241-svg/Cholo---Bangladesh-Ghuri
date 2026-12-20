package com.example.cholo___bangladesh_ghuri.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiItineraryServiceTest {
    private val service = AiItineraryService(groqApiKey = "", geminiApiKey = "")

    private fun plan(
        dest: String = "Sylhet",
        days: Int = 2,
        budget: Int = 50000,
        styles: Set<String> = emptySet(),
        rain: Boolean = false,
    ) = service.generateCuratedOfflineItinerary(dest, days, budget, styles, rain)

    @Test fun twoActivitiesPerDay() {
        assertEquals(6, plan(days = 3).activities.size)
    }

    @Test fun daysAreCappedAtSeven() {
        assertEquals(14, plan(days = 10).activities.size)
    }

    @Test fun zeroDaysStillGivesOneDay() {
        assertEquals(2, plan(days = 0).activities.size)
    }

    @Test fun titleContainsDestinationAndDays() {
        assertEquals("Sylhet 3-Day Escape", plan(days = 3).title)
    }

    @Test fun sylhetStartsWithRatargul() {
        assertTrue(plan().activities[0].title.contains("Ratargul"))
    }

    @Test fun coxsBazarStartsWithInani() {
        assertTrue(plan(dest = "Cox's Bazar").activities[0].title.contains("Inani"))
    }

    @Test fun unknownDestinationUsesCityName() {
        assertTrue(plan(dest = "Pabna").activities[0].title.startsWith("Pabna"))
    }

    @Test fun morningSlotIsNineToHalfPastEleven() {
        val a = plan().activities[0]
        assertEquals(9 * 60, a.startMinuteOfDay)
        assertEquals(11 * 60 + 30, a.endMinuteOfDay)
    }

    @Test fun afternoonSlotIsHalfPastTwoToFour() {
        val a = plan().activities[1]
        assertEquals(14 * 60 + 30, a.startMinuteOfDay)
        assertEquals(16 * 60, a.endMinuteOfDay)
    }

    @Test fun everyActivityHasValidTimeRange() {
        assertTrue(plan(days = 7).activities.all { it.endMinuteOfDay > it.startMinuteOfDay })
    }

    @Test fun activitiesOfOneDayDoNotOverlap() {
        val day1 = plan().activities.filter { it.dayNumber == 1 }
        assertTrue(day1[0].endMinuteOfDay <= day1[1].startMinuteOfDay)
    }

    @Test fun morningAndAfternoonHaveDifferentLatitude() {
        val a = plan().activities
        assertNotEquals(a[0].latitude, a[1].latitude, 0.0)
    }

    @Test fun basePackingListHasFiveItems() {
        assertEquals(5, plan().packingItems.size)
    }

    @Test fun rainGearAddedWhenNeeded() {
        val names = plan(rain = true).packingItems.map { it.name }
        assertTrue(names.contains("Compact Umbrella & Raincoat"))
        assertTrue(names.contains("Waterproof Phone Pouch"))
    }

    @Test fun rainGearNotAddedWhenDry() {
        val names = plan(rain = false).packingItems.map { it.name }
        assertFalse(names.contains("Compact Umbrella & Raincoat"))
    }

    @Test fun adventureStyleAddsFootwear() {
        val names = plan(styles = setOf("Adventure")).packingItems.map { it.name }
        assertTrue(names.contains("Trekking Sandals / Grip Shoes"))
    }

    @Test fun bandarbanAddsFootwear() {
        val names = plan(dest = "Bandarban").packingItems.map { it.name }
        assertTrue(names.contains("Trekking Sandals / Grip Shoes"))
    }

    @Test fun totalCostIsActivitiesPlusDailyBaseWhenBudgetIsLarge() {
        assertEquals(3750, plan(days = 1, budget = 50000).totalEstimatedBdt)
    }

    @Test fun totalCostIsCappedByBudget() {
        assertEquals(5000, plan(days = 5, budget = 5000).totalEstimatedBdt)
    }

    @Test fun lowBudgetIsRaisedToMinimum() {
        assertEquals(3500, plan(days = 1, budget = 1000).totalEstimatedBdt)
    }
}