package com.example.cholo___bangladesh_ghuri.ui.common

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import coil.Coil
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.cholo___bangladesh_ghuri.ui.theme.CholoColors
import com.example.cholo___bangladesh_ghuri.ui.theme.DarkSage
import com.example.cholo___bangladesh_ghuri.ui.theme.SoftGreen

/*
 * Curated Bangladesh scenic & landmark image URLs with graceful Sage-Green gradient fallbacks.
 */
object DestinationImageCatalog {
    fun preloadAll(context: Context) {
        val loader = Coil.imageLoader(context)
        listOf("sylhet", "cox", "sreemangal", "bandarban", "rangamati", "kushtia", "rajshahi", "khulna", "barishal", "dhaka")
            .map { imageUrlForDestination(it) }
            .distinct()
            .forEach { loader.enqueue(ImageRequest.Builder(context).data(it).build()) }
    }

    fun imageUrlForDestination(destination: String): String {
        val d = destination.lowercase()
        return when {
            "sylhet" in d || "ratargul" in d || "jaflong" in d || "bisnakandi" in d ->
                "https://images.unsplash.com/photo-1589308078059-be1415eab4c3?auto=format&fit=crop&w=480&q=70"
            "cox" in d || "inani" in d || "marine" in d || "himchari" in d ->
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=480&q=70"
            "sreemangal" in d || "lawachara" in d || "tea" in d ->
                "https://images.unsplash.com/photo-1564890369478-c89ca6d9cde9?auto=format&fit=crop&w=480&q=70"
            "bandarban" in d || "nilgiri" in d || "boga" in d || "sajek" in d || "konglak" in d ->
                "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=480&q=70"
            "rangamati" in d || "kaptai" in d ->
                "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=480&q=70"
            "kushtia" in d || "lalon" in d || "kuthibari" in d ->
                "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=480&q=70"
            "rajshahi" in d || "bogura" in d || "mahasthan" in d || "padma" in d ->
                "https://images.unsplash.com/photo-1524492412937-b28074a5d7da?auto=format&fit=crop&w=480&q=70"
            "khulna" in d || "sundarban" in d || "bagerhat" in d ->
                "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=480&q=70"
            "barishal" in d || "kuakata" in d || "guava" in d ->
                "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=480&q=70"
            else ->
                "https://images.unsplash.com/photo-1596895111956-bf1cf0599ce5?auto=format&fit=crop&w=480&q=70"
        }
    }

    fun imageUrlForActivity(title: String, location: String): String {
        val text = "$title $location".lowercase()
        return when {
            "food" in text || "lunch" in text || "dinner" in text || "kabab" in text ||
                    "bhuna" in text || "doi" in text || "khaja" in text || "ruti" in text ->
                "https://images.unsplash.com/photo-1585937421612-70a008356fbe?auto=format&fit=crop&w=360&q=70"
            "tea" in text || "nilkantha" in text ->
                "https://images.unsplash.com/photo-1564890369478-c89ca6d9cde9?auto=format&fit=crop&w=360&q=70"
            "beach" in text || "sea" in text || "kuakata" in text ->
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=360&q=70"
            "boat" in text || "river" in text || "lake" in text || "floating" in text ->
                "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=360&q=70"
            "fort" in text || "museum" in text || "mosque" in text || "heritage" in text ||
                    "lalon" in text || "kuthibari" in text || "rajbari" in text ->
                "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=360&q=70"
            "hill" in text || "cloud" in text || "trek" in text || "waterfall" in text ->
                "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=360&q=70"
            else -> imageUrlForDestination(location)
        }
    }
}

@Composable
fun CholoNetworkImage(url: String, contentDescription: String?, modifier: Modifier = Modifier) {
    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = { ImageFallback() },
        error = { ImageFallback() }
    )
}

@Composable
fun ImageFallback() {
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(DarkSage, CholoColors.accent, SoftGreen))
        )
    )
}