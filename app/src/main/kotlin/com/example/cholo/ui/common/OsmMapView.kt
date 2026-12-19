package com.example.cholo.ui.common

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

data class MapPin(
    val title: String,
    val snippet: String,
    val latitude: Double,
    val longitude: Double,
)

private const val OSM_USER_AGENT =
    "CholoBangladeshGhuri/1.0 (https://cholo.bd; nafis.shahriar.project@gmail.com)"

private val CANONICAL_OSM_TILE_SOURCE = XYTileSource(
    "OpenStreetMap",
    0,
    19,
    256,
    ".png",
    arrayOf("https://tile.openstreetmap.org/"),
)

@Composable
fun OsmMapView(
    pins: List<MapPin>,
    centerLat: Double,
    centerLon: Double,
    emptyFallbackMessage: String,
    modifier: Modifier = Modifier,
) {
    if (pins.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = emptyFallbackMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            val baseDir = File(ctx.cacheDir, "osmdroid").apply { mkdirs() }
            val tileDir = File(baseDir, "tiles").apply { mkdirs() }
            Configuration.getInstance().apply {
                userAgentValue = OSM_USER_AGENT
                osmdroidBasePath = baseDir
                osmdroidTileCache = tileDir
            }
            MapView(ctx).apply {
                setTileSource(CANONICAL_OSM_TILE_SOURCE)
                setUseDataConnection(true)
                setMultiTouchControls(true)
                controller.setZoom(13.0)
                controller.setCenter(GeoPoint(centerLat, centerLon))
            }
        },
        update = { mapView ->
            mapView.overlays.clear()
            val geoPoints = pins.map { GeoPoint(it.latitude, it.longitude) }

            pins.forEachIndexed { idx, pin ->
                val marker = Marker(mapView).apply {
                    position = GeoPoint(pin.latitude, pin.longitude)
                    title = "${idx + 1}. ${pin.title}"
                    snippet = pin.snippet
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(marker)
            }

            val first = geoPoints.firstOrNull()
            if (first != null) {
                mapView.controller.setCenter(first)
            } else {
                mapView.controller.setCenter(GeoPoint(centerLat, centerLon))
            }
            mapView.invalidate()
        },
    )
}
