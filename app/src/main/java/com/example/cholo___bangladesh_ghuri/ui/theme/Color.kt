package com.example.cholo___bangladesh_ghuri.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Your palette (same names as before)
val Sage = Color(0xFF557E61)
val DarkSage = Color(0xFF3F684D)
val Background = Color(0xFFF5F7F0)
val SoftGreen = Color(0xFFE8EEE4)
val TextDark = Color(0xFF202820)
val TextGrey = Color(0xFF858C84)
val White = Color.White

val mystical = Color(0xFF55A834)

// Error and warning text (amber, so it stays distinct from the old logo colors)
val WarnColor = Color(0xFFB45F06)

object CholoColors {
    val background: Color
        @Composable get() = if (LocalSettings.current.isDark) Color(0xFF121714) else Background
    val card: Color
        @Composable get() = if (LocalSettings.current.isDark) Color(0xFF1C2420) else White
    val soft: Color
        @Composable get() = if (LocalSettings.current.isDark) Color(0xFF26332B) else SoftGreen
    val text: Color
        @Composable get() = if (LocalSettings.current.isDark) Color(0xFFEAF0EB) else TextDark
    val grey: Color
        @Composable get() = if (LocalSettings.current.isDark) Color(0xFFA3B0A7) else TextGrey
    val accent: Color
        @Composable get() = if (LocalSettings.current.isDark) Color(0xFF5AB834) else Sage
    val onAccent: Color
        @Composable get() = TextDark
}