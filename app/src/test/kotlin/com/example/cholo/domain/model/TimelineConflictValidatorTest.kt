package com.example.cholo.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineConflictValidatorTest {

    private val samplePrayers = listOf(
        PrayerWindow(name = "Dhuhr", startMinuteOfDay = 12 * 60 + 15, endMinuteOfDay = 12 * 60 + 45),
        PrayerWindow(name = "Asr", startMinuteOfDay = 15 * 60 + 45, endMinuteOfDay = 16 * 60 + 15),
    )

    @Test
    fun `returns empty list when activities do not overlap and avoid prayer windows`() {
        val activities = listOf(
            TimelineActivity(id = 1, title = "Boat Ride", dayNumber = 1, startMinuteOfDay = 9 * 60, endMinuteOfDay = 11 * 60),
            TimelineActivity(id = 2, title = "Lunch", dayNumber = 1, startMinuteOfDay = 13 * 60, endMinuteOfDay = 14 * 60),
        )

        val conflicts = validatePrayerAndTimeConflicts(activities, samplePrayers)
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `detects overlapping activities on the same day`() {
        val activities = listOf(
            TimelineActivity(id = 1, title = "Ratargul Swamp", dayNumber = 1, startMinuteOfDay = 9 * 60, endMinuteOfDay = 11 * 60),
            TimelineActivity(id = 2, title = "Bisnakandi", dayNumber = 1, startMinuteOfDay = 10 * 60 + 30, endMinuteOfDay = 12 * 60),
        )

        val conflicts = validatePrayerAndTimeConflicts(activities, samplePrayers)
        assertEquals(
            listOf(TimelineConflict.ActivityOverlap(firstActivityId = 1, secondActivityId = 2, dayNumber = 1)),
            conflicts,
        )
    }

    @Test
    fun `allows same time slots on different days`() {
        val activities = listOf(
            TimelineActivity(id = 1, title = "Day 1 Walk", dayNumber = 1, startMinuteOfDay = 9 * 60, endMinuteOfDay = 11 * 60),
            TimelineActivity(id = 2, title = "Day 2 Walk", dayNumber = 2, startMinuteOfDay = 9 * 60, endMinuteOfDay = 11 * 60),
        )

        val conflicts = validatePrayerAndTimeConflicts(activities, samplePrayers)
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `detects prayer overlap for prayer-sensitive activity`() {
        val activities = listOf(
            TimelineActivity(
                id = 1,
                title = "Museum Tour",
                dayNumber = 1,
                startMinuteOfDay = 12 * 60,
                endMinuteOfDay = 13 * 60,
                isPrayerSensitive = true,
            ),
        )

        val conflicts = validatePrayerAndTimeConflicts(activities, samplePrayers)
        assertEquals(
            listOf(
                TimelineConflict.PrayerOverlap(
                    activityId = 1,
                    activityTitle = "Museum Tour",
                    prayerName = "Dhuhr",
                    dayNumber = 1,
                ),
            ),
            conflicts,
        )
    }

    @Test
    fun `ignores prayer overlap when activity is not prayer-sensitive`() {
        val activities = listOf(
            TimelineActivity(
                id = 1,
                title = "Train Transit",
                dayNumber = 1,
                startMinuteOfDay = 12 * 60,
                endMinuteOfDay = 13 * 60,
                isPrayerSensitive = false,
            ),
        )

        val conflicts = validatePrayerAndTimeConflicts(activities, samplePrayers)
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `detects invalid time range when end is not after start`() {
        val activities = listOf(
            TimelineActivity(id = 1, title = "Broken Slot", dayNumber = 1, startMinuteOfDay = 10 * 60, endMinuteOfDay = 10 * 60),
        )

        val conflicts = validatePrayerAndTimeConflicts(activities, samplePrayers)
        assertEquals(
            listOf(TimelineConflict.InvalidTimeRange(activityId = 1, activityTitle = "Broken Slot")),
            conflicts,
        )
    }
}
