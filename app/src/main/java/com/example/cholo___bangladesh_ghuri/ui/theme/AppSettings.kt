package com.example.cholo___bangladesh_ghuri.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("cholo_settings", Context.MODE_PRIVATE)

    var isBangla by mutableStateOf(prefs.getBoolean("bangla", false))
        private set

    var isDark by mutableStateOf(prefs.getBoolean("dark", false))
        private set

    fun updateBangla(v: Boolean) {
        isBangla = v
        prefs.edit().putBoolean("bangla", v).apply()
    }

    fun updateDark(v: Boolean) {
        isDark = v
        prefs.edit().putBoolean("dark", v).apply()
    }
}

val LocalSettings = staticCompositionLocalOf<AppSettings> { error("no settings") }

@Composable
fun tr(en: String, bn: String): String =
    if (LocalSettings.current.isBangla) bn else en