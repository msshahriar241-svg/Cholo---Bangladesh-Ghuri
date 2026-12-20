package com.example.cholo.data.remote

data class WeatherSummary(
    val temperatureC: Int,
    val conditionLabel: String,
    val precipitationProbability: Int,
    val needsRainGear: Boolean,
) {
    val badgeText: String
        get() = "$temperatureC°C • $conditionLabel"
}
