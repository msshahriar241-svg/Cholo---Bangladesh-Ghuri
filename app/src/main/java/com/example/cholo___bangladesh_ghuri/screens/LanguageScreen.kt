package com.example.cholo___bangladesh_ghuri.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cholo___bangladesh_ghuri.ui.theme.*

@Composable
fun LanguageScreen(onLanguageSelected: (Boolean) -> Unit) {
    val settings = LocalSettings.current

    ScreenColumn {
        BrandHeader()

        Spacer(Modifier.height(30.dp))

        AuthCard {
            Text(
                "Choose your language",
                fontSize = 26.sp, fontFamily = FontFamily.Serif, color = TextDark
            )
            Spacer(Modifier.height(5.dp))
            Text("আপনার পছন্দের ভাষা বেছে নিন", fontSize = 13.sp, color = TextGrey)

            Spacer(Modifier.height(26.dp))

            // Simple basic buttons: tap = choose and save setting
            PrimaryButton("English") {
                settings.updateBangla(false)
                onLanguageSelected(false)
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton("বাংলা") {
                settings.updateBangla(true)
                onLanguageSelected(true)
            }
        }
    }
}