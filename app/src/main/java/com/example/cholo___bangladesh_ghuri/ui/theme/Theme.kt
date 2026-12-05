package com.example.cholo___bangladesh_ghuri.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkAccent = Color(0xFF5AB834)

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    secondary = DarkSage,
    tertiary = DarkAccent,
    background = Color(0xFF121714),
    surface = Color(0xFF1C2420),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFEAF0EB),
    onSurface = Color(0xFFEAF0EB)
)

private val LightColorScheme = lightColorScheme(
    primary = Sage,
    secondary = DarkSage,
    tertiary = Sage,
    background = Background,
    surface = White,
    onPrimary = White,
    onSecondary = White,
    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun CholoBangladeshGhuriTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}