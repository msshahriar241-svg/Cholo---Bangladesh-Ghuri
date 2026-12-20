package com.example.cholo___bangladesh_ghuri.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cholo___bangladesh_ghuri.ui.theme.*

@Composable
fun WelcomeScreen(isBangla: Boolean, onStart: () -> Unit) {
    ScreenColumn {
        BrandHeader()

        // Scenic picture with the headline on top (same look as your login page)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
        ) {
            ScenicIllustration(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(25.dp))
            )

            Column(modifier = Modifier.padding(start = 30.dp, top = 20.dp)) {
                Text(
                    t(isBangla, "Your Journey", " "),
                    fontSize = 34.sp, fontFamily = TitleFont, fontWeight = FontWeight.Normal, color = TextDark
                )
                Text(
                    t(isBangla, "Beautifully", " "),
                    fontSize = 34.sp, fontFamily = FontFamily.Serif, color = mystical
                )
                Text(
                    t(isBangla, "Planned", " "),
                    fontSize = 34.sp, fontFamily = FontFamily.Serif, color = TextDark
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 23.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                t(isBangla, "Let's explore Bangladesh!", "চলো, বাংলাদেশ ঘুরে দেখি!"),
                fontSize = 24.sp, fontFamily = FontFamily.Serif, color = TextDark,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                t(
                    isBangla,
                    "Discover new places and plan your next journey.",
                    "নতুন জায়গা খুঁজুন, ভ্রমণের পরিকল্পনা করুন।"
                ),
                fontSize = 13.sp, color = TextGrey, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton(t(isBangla, "Get Started", "শুরু করুন"), onClick = onStart)
            Spacer(Modifier.height(14.dp))
            Text(
                t(
                    isBangla,
                    "Demo version • Accounts are saved only on this phone",
                    "ডেমো সংস্করণ • অ্যাকাউন্ট শুধু এই ফোনে সংরক্ষিত থাকে"
                ),
                fontSize = 10.sp, color = TextGrey, textAlign = TextAlign.Center
            )
        }
    }
}