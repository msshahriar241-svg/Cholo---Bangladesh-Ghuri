package com.example.cholo.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@Serializable
data class ChatCompletionRequest(
    val model: String = "llama-3.3-70b-versatile",
    val messages: List<ChatMessageDto>,
    val temperature: Double = 0.4,
)

@Serializable
data class ChatMessageDto(
    val role: String,
    val content: String,
)

@Serializable
data class ChatCompletionResponse(
    val choices: List<ChatChoiceDto> = emptyList(),
)

@Serializable
data class ChatChoiceDto(
    val message: ChatMessageDto? = null,
)

interface AiChatCompletionApi {
    @POST("openai/v1/chat/completions")
    suspend fun createCompletion(
        @Header("Authorization") authorization: String,
        @Body request: ChatCompletionRequest,
    ): ChatCompletionResponse
}

data class GeneratedActivity(
    val dayNumber: Int,
    val title: String,
    val locationName: String,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val estimatedCostBdt: Int,
    val latitude: Double,
    val longitude: Double,
    val isPrayerSensitive: Boolean = true,
)

data class GeneratedPackingItem(
    val name: String,
    val category: String,
)

data class GeneratedItinerary(
    val title: String,
    val destination: String,
    val totalEstimatedBdt: Int,
    val activities: List<GeneratedActivity>,
    val packingItems: List<GeneratedPackingItem>,
)

class AiItineraryService(
    private val groqApiKey: String = System.getenv("GROQ_API_KEY").orEmpty(),
    private val geminiApiKey: String = System.getenv("GEMINI_API_KEY").orEmpty(),
) {
    fun hasApiKey(): Boolean = groqApiKey.isNotBlank() || geminiApiKey.isNotBlank()

    fun generateCuratedOfflineItinerary(
        destination: String,
        days: Int,
        budgetBdt: Int,
        styles: Set<String>,
        needsRainGear: Boolean,
    ): GeneratedItinerary {
        val (baseLat, baseLon) = BangladeshCoordinates.forDestination(destination)
        val activities = mutableListOf<GeneratedActivity>()

        val spots = curatedSpotsFor(destination)
        for (day in 1..days.coerceIn(1, 7)) {
            val morningSpot = spots[(day * 2 - 2) % spots.size]
            val afternoonSpot = spots[(day * 2 - 1) % spots.size]

            // 09:00 - 11:30 (before Dhuhr ~12:08)
            activities += GeneratedActivity(
                dayNumber = day,
                title = morningSpot.first,
                locationName = morningSpot.second,
                startMinuteOfDay = 9 * 60,
                endMinuteOfDay = 11 * 60 + 30,
                estimatedCostBdt = morningSpot.third,
                latitude = baseLat + (day * 0.01),
                longitude = baseLon + (day * 0.01),
            )

            // 14:30 - 16:00 (between Dhuhr and Asr ~16:15)
            activities += GeneratedActivity(
                dayNumber = day,
                title = afternoonSpot.first,
                locationName = afternoonSpot.second,
                startMinuteOfDay = 14 * 60 + 30,
                endMinuteOfDay = 16 * 60,
                estimatedCostBdt = afternoonSpot.third,
                latitude = baseLat - (day * 0.008),
                longitude = baseLon + (day * 0.012),
            )
        }

        val packing = mutableListOf(
            GeneratedPackingItem("National ID / Passport", "Documents"),
            GeneratedPackingItem("Power Bank (20,000mAh)", "Electronics"),
            GeneratedPackingItem("Light Cotton Kurta / Shirts", "Clothing"),
            GeneratedPackingItem("Travel Prayer Mat", "Essentials"),
            GeneratedPackingItem("Mosquito Repellent", "Health"),
        )
        if (needsRainGear) {
            packing += GeneratedPackingItem("Compact Umbrella & Raincoat", "Weather")
            packing += GeneratedPackingItem("Waterproof Phone Pouch", "Weather")
        }
        if (styles.contains("Adventure") || destination.contains("Bandarban", ignoreCase = true)) {
            packing += GeneratedPackingItem("Trekking Sandals / Grip Shoes", "Footwear")
        }

        val totalCost = activities.sumOf { it.estimatedCostBdt } + (days * 1800)
        return GeneratedItinerary(
            title = "$destination $days-Day Escape",
            destination = destination,
            totalEstimatedBdt = totalCost.coerceAtMost(budgetBdt.coerceAtLeast(3500)),
            activities = activities,
            packingItems = packing,
        )
    }

    private fun curatedSpotsFor(destination: String): List<Triple<String, String, Int>> {
        val d = destination.trim()
        return when {
            d.contains("Sylhet", ignoreCase = true) -> listOf(
                Triple("Ratargul Swamp Forest Boat Ride", "Gowainghat, Sylhet", 850),
                Triple("Jaflong Stone & Riverbed", "Jaflong, Sylhet", 1100),
                Triple("Bisnakandi Valley & Stream", "Bisnakandi, Sylhet", 1200),
                Triple("Malnicherra Tea Estate Walk", "Sylhet Sadar", 400),
            )
            d.contains("Cox", ignoreCase = true) -> listOf(
                Triple("Inani Beach Coral Sunrise", "Inani, Cox's Bazar", 600),
                Triple("Marine Drive Scenic Ride", "Marine Drive, Cox's Bazar", 1500),
                Triple("Himchari Waterfall & Hilltop", "Himchari, Cox's Bazar", 550),
                Triple("Radiant Fish World & Local Dinner", "Cox's Bazar Town", 950),
            )
            d.contains("Sreemangal", ignoreCase = true) -> listOf(
                Triple("Lawachara Rainforest Trail", "Lawachara, Sreemangal", 700),
                Triple("Seven-Layer Tea at Nilkantha", "Kalighat, Sreemangal", 350),
                Triple("Baikka Beel Wetland Birding", "Hail Haor, Sreemangal", 900),
                Triple("Madhabpur Lake Tea Hills", "Kamalganj, Sreemangal", 500),
            )
            d.contains("Bandarban", ignoreCase = true) -> listOf(
                Triple("Nilgiri Cloud-Level Sunrise", "Thanchi Road, Bandarban", 1400),
                Triple("Boga Lake Trek & Village", "Ruma, Bandarban", 1600),
                Triple("Chimbuk Hill & Shoilopropat", "Bandarban Sadar", 800),
                Triple("Sangu River Wooden Boat", "Thanchi, Bandarban", 1100),
            )
            d.contains("Kushtia", ignoreCase = true) -> listOf(
                Triple("Lalon Shah Mazar & Folk Evening", "Cheuria, Kushtia", 450),
                Triple("Shilaidaha Rabindra Kuthibari", "Kumarkhali, Kushtia", 650),
                Triple("Hardinge Bridge & Padma Bank", "Paksey-Bheramara, Kushtia", 750),
                Triple("Kalai Ruti & Tiler Khaja Tasting", "Kushtia Town", 350),
            )
            d.contains("Rajshahi", ignoreCase = true) -> listOf(
                Triple("Varendra Research Museum", "Rajshahi City", 400),
                Triple("Puthia Rajbari & Temple Complex", "Puthia, Rajshahi", 750),
                Triple("Padma Riverbank Sunset Walk", "T-Badh, Rajshahi", 300),
                Triple("Bagha Mosque Heritage Visit", "Bagha, Rajshahi", 650),
            )
            d.contains("Rangamati", ignoreCase = true) -> listOf(
                Triple("Kaptai Lake Wooden Boat Cruise", "Kaptai Lake, Rangamati", 1200),
                Triple("Hanging Bridge & Lakefront", "Tabalchari, Rangamati", 450),
                Triple("Shuvolong Waterfall Excursion", "Barkal, Rangamati", 950),
                Triple("Chakma Rajbari & Bamboo Chicken", "Rajbari, Rangamati", 700),
            )
            d.contains("Bogura", ignoreCase = true) || d.contains("Bogra", ignoreCase = true) -> listOf(
                Triple("Mahasthangarh Ancient Citadel", "Shibganj, Bogura", 600),
                Triple("Behula Lakshindar Basor Ghor", "Gokul Medh, Bogura", 450),
                Triple("Vasu Vihara Buddhist Ruins", "Shibganj, Bogura", 500),
                Triple("Authentic Bogura Doi & Kebab", "Satmatha, Bogura", 400),
            )
            d.contains("Khulna", ignoreCase = true) || d.contains("Sundarban", ignoreCase = true) -> listOf(
                Triple("Sixty Dome Mosque Heritage", "Bagerhat, Khulna", 750),
                Triple("Karamjal Sundarbans Eco-Park", "Mongla, Khulna", 1400),
                Triple("Rupsha Riverfront Boat & Walk", "Rupsha, Khulna", 500),
                Triple("Chui Jhal Mutton Feast", "Khulna City", 650),
            )
            d.contains("Barishal", ignoreCase = true) || d.contains("Barisal", ignoreCase = true) -> listOf(
                Triple("Vimruli Floating Guava Market", "Jhalokati-Barishal", 900),
                Triple("Guthia Baitul Aman Mosque", "Wazirpur, Barishal", 450),
                Triple("Durga Sagar Dighi & Birding", "Babuganj, Barishal", 400),
                Triple("Kirtankhola River Launch Walk", "Barishal Sadar", 500),
            )
            d.contains("Kuakata", ignoreCase = true) -> listOf(
                Triple("Kuakata Sunrise & Sunset Beach", "Kuakata Sea Beach", 500),
                Triple("Fatrar Char Mangrove Boat", "Kuakata Coast", 1100),
                Triple("Gangamati Reserved Forest Walk", "Gangamati, Kuakata", 650),
                Triple("Rakhine Market & Fresh Seafood", "Kuakata Town", 750),
            )
            d.contains("Sajek", ignoreCase = true) -> listOf(
                Triple("Konglak Para Cloud Peak Hike", "Konglak, Sajek Valley", 900),
                Triple("Ruilui Para Sunset Ridge", "Ruilui, Sajek Valley", 600),
                Triple("Sajek Helipad Stargazing", "Sajek Valley", 350),
                Triple("Bamboo Chicken & Hilltop Tea", "Sajek Bazar", 550),
            )
            d.contains("Dhaka", ignoreCase = true) -> listOf(
                Triple("Lalbagh Fort Heritage Walk", "Old Dhaka", 450),
                Triple("Ahsan Manzil & Sadarghat", "Buriganga, Dhaka", 500),
                Triple("Star Kabab & Bakarkhani Tasting", "Dhanmondi, Dhaka", 650),
                Triple("Hatirjheel Evening Promenade", "Dhaka Central", 300),
            )
            else -> {
                val city = d.ifBlank { "Bangladesh" }
                listOf(
                    Triple("$city Heritage & Landmark Walk", "$city Sadar", 550),
                    Triple("$city Riverfront & Nature Trail", "$city Outskirts", 700),
                    Triple("$city Local Food & Bazaar Tasting", "$city Town Center", 450),
                    Triple("$city Cultural Museum & Sunset Point", "$city Central", 500),
                )
            }
        }
    }
}
