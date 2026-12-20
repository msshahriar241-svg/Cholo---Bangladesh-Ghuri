package com.example.cholo.data.remote

object BangladeshCoordinates {
    private val knownDestinations = mapOf(
        "dhaka" to (23.8103 to 90.4125),
        "sylhet" to (24.8949 to 91.8687),
        "cox's bazar" to (21.4272 to 92.0058),
        "coxs bazar" to (21.4272 to 92.0058),
        "chattogram" to (22.3569 to 91.7832),
        "chittagong" to (22.3569 to 91.7832),
        "bandarban" to (22.1953 to 92.2184),
        "rangamati" to (22.7324 to 92.2985),
        "sajek" to (23.3818 to 92.2938),
        "sundarbans" to (21.9497 to 89.1833),
        "rajshahi" to (24.3745 to 88.6042),
        "khulna" to (22.8456 to 89.5403),
    )

    fun forDestination(destination: String): Pair<Double, Double> {
        val normalized = destination.trim().lowercase()
        return knownDestinations.entries.firstOrNull { normalized.contains(it.key) }?.value
            ?: (23.8103 to 90.4125)
    }

    fun conditionLabelForCode(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2, 3 -> "Partly Cloudy"
        45, 48 -> "Foggy"
        in 51..67 -> "Rainy"
        in 71..77 -> "Snow"
        in 80..82 -> "Showers"
        in 95..99 -> "Thunderstorm"
        else -> "Fair"
    }
}
