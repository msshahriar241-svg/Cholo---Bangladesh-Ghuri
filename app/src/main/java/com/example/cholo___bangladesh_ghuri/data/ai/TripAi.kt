package com.example.cholo___bangladesh_ghuri.data.ai

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class AiStop(
    val time: String,
    val title: String,
    val type: String,
    val minutes: Int,
    val note: String = ""
)

@Serializable
data class AiDay(val day: Int, val stops: List<AiStop>)

@Serializable
data class AiPlan(val days: List<AiDay>)

@Serializable
data class AiEdit(val op: String, val day: Int, val index: Int = -1, val stop: AiStop? = null)

@Serializable
data class AiReply(val reply: String, val edits: List<AiEdit> = emptyList())

object TripAi {
    private val json = Json { ignoreUnknownKeys = true }
    private val types = setOf("meal", "sight", "rest", "prayer")

    private fun toMin(t: String): Int? {
        val p = t.split(":")
        if (p.size != 2) return null
        val h = p[0].toIntOrNull() ?: return null
        val m = p[1].toIntOrNull() ?: return null
        return if (h in 0..23 && m in 0..59) h * 60 + m else null
    }

    fun validDay(stops: List<AiStop>): Boolean {
        var end = -1
        for (s in stops) {
            val st = toMin(s.time) ?: return false
            if (s.type !in types || s.minutes <= 0 || st < end) return false
            end = st + s.minutes
        }
        return true
    }

    suspend fun plan(
        dest: String,
        days: Int,
        budget: String,
        style: String,
        interests: String,
        places: List<String>,
        busy: String = ""
    ): AiPlan? {

        val prompt =
            """
        Return only valid JSON. Do not use Markdown or code fences.

        Required JSON structure:
        {
          "days": [
            {
              "day": 1,
              "stops": [
                {
                  "time": "09:00",
                  "title": "Inani Beach",
                  "type": "sight",
                  "minutes": 60,
                  "note": "Enjoy the beach"
                }
              ]
            }
          ]
        }

        Plan exactly $days days in $dest.
        Budget: $budget.
        Travel style: $style.
        Interests: $interests.

        Available sightseeing places:
        ${places.joinToString(", ")}

        Rules:
        - Sightseeing titles must come only from the available places list.
        - The type must be exactly one of: meal, sight, rest, prayer.
        - Times must use HH:mm format and be in ascending order.
        - No overlapping activities.
        - Do not add meals or prayers. Add short rest stops only.
        - These times are already taken, schedule nothing inside them: ${'$'}busy
        - Return exactly $days days.
        """.trimIndent()

        // Step 1: Call Gemini
        val raw = GeminiClient.ask(prompt)

        if (raw.isNullOrBlank()) {
            android.util.Log.e("TripAI", "STEP 1 FAILED: Gemini returned null or empty response")
            return null
        }

        android.util.Log.d("TripAI", "STEP 1 SUCCESS: Gemini response received")
        android.util.Log.d("TripAI", "RAW RESPONSE: ${raw.take(4000)}")

        // Step 2: Decode JSON
        val p = runCatching {
            json.decodeFromString<AiPlan>(raw)
        }.onFailure {
            android.util.Log.e("TripAI", "STEP 2 FAILED: JSON decoding error", it)
        }.getOrNull() ?: return null

        android.util.Log.d("TripAI", "STEP 2 SUCCESS: JSON decoded")

        // Step 3: Check number of days
        if (p.days.size != days) {
            android.util.Log.e(
                "TripAI",
                "STEP 3 FAILED: Expected $days days, received ${p.days.size}"
            )
            return null
        }

        android.util.Log.d("TripAI", "STEP 3 SUCCESS: Correct number of days")

        // Step 4: Validate each day
        p.days.forEachIndexed { index, day ->
            if (!validDay(day.stops)) {
                android.util.Log.e("TripAI", "STEP 4 FAILED: Invalid schedule on day ${index + 1}")
                return null
            }
        }

        android.util.Log.d("TripAI", "STEP 4 SUCCESS: All days valid")

        // Step 5: Validate sightseeing places
        val invalidStops = p.days
            .flatMap { it.stops }
            .filter { it.type == "sight" }
            .filter { stop ->
                places.none {
                    it.trim().equals(stop.title.trim(), ignoreCase = true)
                }
            }

        if (invalidStops.isNotEmpty()) {
            android.util.Log.e(
                "TripAI",
                "STEP 5 FAILED: Unknown sightseeing places: ${invalidStops.map { it.title }}"
            )
            return null
        }

        android.util.Log.d("TripAI", "STEP 5 SUCCESS: All sightseeing places matched")

        android.util.Log.d("TripAI", "ITINERARY GENERATED SUCCESSFULLY")

        return p
    }


    suspend fun assist(current: AiPlan, request: String, places: List<String>): AiReply? {
        val prompt =
            "Return only JSON: {\"reply\":\"short answer\",\"edits\":[{\"op\":\"replace|remove|add\",\"day\":1,\"index\":0,\"stop\":{...}}]}. " +
                    "Current itinerary: ${json.encodeToString(current)}. User request: $request. " +
                    "Sight titles only from: ${places.joinToString(", ")}. Keep times ascending with no overlaps."
        val raw = GeminiClient.ask(prompt) ?: return null
        return runCatching { json.decodeFromString<AiReply>(raw) }.getOrNull()
    }

    fun apply(current: AiPlan, edits: List<AiEdit>): AiPlan? {
        val days = current.days.map { it.stops.toMutableList() }.toMutableList()
        for (e in edits) {
            val d = days.getOrNull(e.day - 1) ?: return null
            when (e.op) {
                "remove" -> if (e.index in d.indices) d.removeAt(e.index) else return null
                "replace" -> if (e.index in d.indices && e.stop != null) d[e.index] = e.stop else return null
                "add" -> if (e.stop != null) d.add(e.stop) else return null
                else -> return null
            }
            d.sortBy { toMin(it.time) ?: 0 }
        }
        if (days.any { !validDay(it) }) return null
        return AiPlan(current.days.mapIndexed { i, x -> AiDay(x.day, days[i]) })
    }
}