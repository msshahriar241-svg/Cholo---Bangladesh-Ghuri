package com.example.cholo___bangladesh_ghuri.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineConflictValidatorTest {
    private fun act(id: Long, day: Int, start: Int, end: Int, prayer: Boolean = false) =
        TimelineActivity(id, "Activity $id", day, start, end, prayer)

    private val dhuhr = PrayerWindow("Dhuhr", 12 * 60, 12 * 60 + 30)

    @Test fun noActivitiesGivesNoConflicts() {
        assertTrue(validatePrayerAndTimeConflicts(emptyList(), listOf(dhuhr)).isEmpty())
    }

    @Test fun separateActivitiesGiveNoConflicts() {
        val list = listOf(act(1, 1, 9 * 60, 10 * 60), act(2, 1, 10 * 60 + 30, 11 * 60))
        assertTrue(validatePrayerAndTimeConflicts(list, emptyList()).isEmpty())
    }

    @Test fun backToBackActivitiesDoNotOverlap() {
        val list = listOf(act(1, 1, 9 * 60, 10 * 60), act(2, 1, 10 * 60, 11 * 60))
        assertTrue(validatePrayerAndTimeConflicts(list, emptyList()).isEmpty())
    }

    @Test fun endBeforeStartIsInvalidRange() {
        val result = validatePrayerAndTimeConflicts(listOf(act(1, 1, 600, 540)), emptyList())
        assertEquals(1, result.size)
        assertTrue(result[0] is TimelineConflict.InvalidTimeRange)
    }

    @Test fun zeroLengthActivityIsInvalidRange() {
        val result = validatePrayerAndTimeConflicts(listOf(act(1, 1, 600, 600)), emptyList())
        assertTrue(result[0] is TimelineConflict.InvalidTimeRange)
    }

    @Test fun overlappingActivitiesOnSameDayAreReported() {
        val list = listOf(act(1, 1, 9 * 60, 10 * 60), act(2, 1, 9 * 60 + 30, 10 * 60 + 30))
        val result = validatePrayerAndTimeConflicts(list, emptyList())
        assertEquals(listOf<TimelineConflict>(TimelineConflict.ActivityOverlap(1, 2, 1)), result)
    }

    @Test fun overlapOnDifferentDaysIsIgnored() {
        val list = listOf(act(1, 1, 9 * 60, 10 * 60), act(2, 2, 9 * 60, 10 * 60))
        assertTrue(validatePrayerAndTimeConflicts(list, emptyList()).isEmpty())
    }

    @Test fun prayerSensitiveActivityDuringPrayerIsReported() {
        val list = listOf(act(1, 1, 12 * 60 + 10, 13 * 60, prayer = true))
        val result = validatePrayerAndTimeConflicts(list, listOf(dhuhr))
        assertEquals(1, result.size)
        val c = result[0] as TimelineConflict.PrayerOverlap
        assertEquals("Dhuhr", c.prayerName)
        assertEquals(1L, c.activityId)
        assertEquals(1, c.dayNumber)
    }

    @Test fun nonSensitiveActivityDuringPrayerIsAllowed() {
        val list = listOf(act(1, 1, 12 * 60 + 10, 13 * 60, prayer = false))
        assertTrue(validatePrayerAndTimeConflicts(list, listOf(dhuhr)).isEmpty())
    }

    @Test fun activityEndingWhenPrayerStartsIsAllowed() {
        val list = listOf(act(1, 1, 11 * 60, 12 * 60, prayer = true))
        assertTrue(validatePrayerAndTimeConflicts(list, listOf(dhuhr)).isEmpty())
    }

    @Test fun activityStartingWhenPrayerEndsIsAllowed() {
        val list = listOf(act(1, 1, 12 * 60 + 30, 13 * 60, prayer = true))
        assertTrue(validatePrayerAndTimeConflicts(list, listOf(dhuhr)).isEmpty())
    }

    @Test fun invalidRangeActivityIsNotCheckedForOverlap() {
        val list = listOf(act(1, 1, 700, 600), act(2, 1, 600, 700))
        val result = validatePrayerAndTimeConflicts(list, emptyList())
        assertEquals(1, result.size)
        assertTrue(result[0] is TimelineConflict.InvalidTimeRange)
    }
}