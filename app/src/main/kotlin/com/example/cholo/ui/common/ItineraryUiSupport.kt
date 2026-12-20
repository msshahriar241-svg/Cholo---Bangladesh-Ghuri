package com.example.cholo.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.example.cholo.ui.theme.CholoSurfaceContainer

object DestinationImageCatalog {
    fun imageUrlFor(destination: String): String {
        val key = destination.trim().lowercase()
        return when {
            key.contains("sylhet") -> "https://images.unsplash.com/photo-1589308078059-be1415eab4c3?w=800"
            key.contains("cox") -> "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"
            key.contains("bandarban") || key.contains("sajek") -> "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=800"
            else -> "https://images.unsplash.com/photo-1524492412937-b28074a5d7da?w=800"
        }
    }

    fun imageUrlForDestination(destination: String): String = imageUrlFor(destination)

    fun imageUrlForActivity(title: String, locationName: String): String =
        imageUrlFor("$title $locationName")
}

@Composable
fun CholoNetworkImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    Box(
        modifier = modifier.background(
            color = CholoSurfaceContainer,
            shape = MaterialTheme.shapes.medium,
        ),
    )
}
