package com.example.cholo.domain.model

data class PrayerWindow(
    val name: String,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
)

data class TimelineActivity(
    val id: Long,
    val title: String,
    val dayNumber: Int,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val isPrayerSensitive: Boolean,
)

data class ScheduleConflict(
    val activityId: Long,
    val reason: String,
)

fun validatePrayerAndTimeConflicts(
    activities: List<TimelineActivity>,
    prayerWindows: List<PrayerWindow>,
): List<ScheduleConflict> {
    val conflicts = mutableListOf<ScheduleConflict>()
    for (activity in activities) {
        if (!activity.isPrayerSensitive) continue
        for (prayer in prayerWindows) {
            val overlaps = activity.startMinuteOfDay < prayer.endMinuteOfDay &&
                activity.endMinuteOfDay > prayer.startMinuteOfDay
            if (overlaps) {
                conflicts += ScheduleConflict(
                    activityId = activity.id,
                    reason = "${activity.title} overlaps with ${prayer.name}",
                )
            }
        }
    }
    return conflicts
}
