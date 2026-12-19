package com.example.cholo___bangladesh_ghuri.data.remote

import android.util.Log
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class Place(val name: String, val lat: Double, val lon: Double)

object PlaceFinder {
    private val http = OkHttpClient.Builder()
        .dns(com.example.cholo___bangladesh_ghuri.core.network.Ipv4First)
        .callTimeout(8, TimeUnit.SECONDS)
        .build()
    private val cache = HashMap<String, List<Place>>()

    private val mirrors = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
        "https://overpass.private.coffee/api/interpreter"
    )

    fun sights(dest: String): List<Place> {
        cache[dest.lowercase()]?.let { return it }
        val (lat, lon) = BangladeshCoordinates.forDestination(dest)
        if (lat == 23.8103 && !dest.contains("dhaka", true)) return emptyList()
        val q = "[out:json][timeout:20];nwr(around:20000,$lat,$lon)[tourism~\"attraction|viewpoint|museum\"][name];out center 40;"
        for (u in mirrors) {
            val res = runCatching {
                val req = Request.Builder().url(u).header("User-Agent", "Cholo-CSE327")
                    .post(FormBody.Builder().add("data", q).build()).build()
                http.newCall(req).execute().use { r ->
                    val t = r.body?.string().orEmpty().trim()
                    if (!r.isSuccessful || !t.startsWith("{")) error("bad reply ${r.code}: ${t.take(80)}")
                    val e = JSONObject(t).getJSONArray("elements")
                    (0 until e.length()).mapNotNull {
                        val o = e.getJSONObject(it)
                        val c = o.optJSONObject("center")
                        val la = if (o.has("lat")) o.getDouble("lat") else c?.getDouble("lat")
                        val lo = if (o.has("lon")) o.getDouble("lon") else c?.getDouble("lon")
                        if (la == null || lo == null) null else Place(o.getJSONObject("tags").getString("name"), la, lo)
                    }.distinctBy { it.name.lowercase() }.take(25)
                }
            }.onFailure { Log.e("TripAI", "OVERPASS $u FAILED: ${it.message}") }.getOrNull()
            if (!res.isNullOrEmpty()) {
                cache[dest.lowercase()] = res
                return res
            }
        }
        return emptyList()
    }
}