package com.example.cholo___bangladesh_ghuri.domain.model

/*
 * Represents a scheduled activity slot on a specific trip day.
 * Times are expressed as minutes from midnight (0..1439).
 */
data class TimelineActivity(
    val id: Long,
    val title: String,
    val dayNumber: Int,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val isPrayerSensitive: Boolean = true,
)

/*
 * Represents a prayer time window in minutes from midnight (0..1439).
 */
data class PrayerWindow(
    val name: String,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
)

sealed interface TimelineConflict {
    data class InvalidTimeRange(
        val activityId: Long,
        val activityTitle: String,
    ) : TimelineConflict

    data class ActivityOverlap(
        val firstActivityId: Long,
        val secondActivityId: Long,
        val dayNumber: Int,
    ) : TimelineConflict

    data class PrayerOverlap(
        val activityId: Long,
        val activityTitle: String,
        val prayerName: String,
        val dayNumber: Int,
    ) : TimelineConflict
}

/*
 * Validates a list of [TimelineActivity] items against each other (per day) and against
 * [prayerWindows] for prayer-sensitive activities.
 */
fun validatePrayerAndTimeConflicts(
    activities: List<TimelineActivity>,
    prayerWindows: List<PrayerWindow>,
): List<TimelineConflict> {
    val conflicts = mutableListOf<TimelineConflict>()

    for (activity in activities) {
        if (activity.endMinuteOfDay <= activity.startMinuteOfDay) {
            conflicts += TimelineConflict.InvalidTimeRange(
                activityId = activity.id,
                activityTitle = activity.title,
            )
            continue
        }

        if (activity.isPrayerSensitive) {
            for (prayer in prayerWindows) {
                if (rangesOverlap(
                        activity.startMinuteOfDay,
                        activity.endMinuteOfDay,
                        prayer.startMinuteOfDay,
                        prayer.endMinuteOfDay,
                    )
                ) {
                    conflicts += TimelineConflict.PrayerOverlap(
                        activityId = activity.id,
                        activityTitle = activity.title,
                        prayerName = prayer.name,
                        dayNumber = activity.dayNumber,
                    )
                }
            }
        }
    }

    val byDay = activities
        .filter { it.endMinuteOfDay > it.startMinuteOfDay }
        .groupBy { it.dayNumber }

    for ((day, dayActivities) in byDay) {
        val sorted = dayActivities.sortedBy { it.startMinuteOfDay }
        for (i in sorted.indices) {
            val first = sorted[i]
            for (j in i + 1 until sorted.size) {
                val second = sorted[j]
                if (second.startMinuteOfDay >= first.endMinuteOfDay) break
                if (rangesOverlap(
                        first.startMinuteOfDay,
                        first.endMinuteOfDay,
                        second.startMinuteOfDay,
                        second.endMinuteOfDay,
                    )
                ) {
                    conflicts += TimelineConflict.ActivityOverlap(
                        firstActivityId = first.id,
                        secondActivityId = second.id,
                        dayNumber = day,
                    )
                }
            }
        }
    }

    return conflicts
}

private fun rangesOverlap(
    startA: Int,
    endA: Int,
    startB: Int,
    endB: Int,
): Boolean = startA < endB && endA > startB