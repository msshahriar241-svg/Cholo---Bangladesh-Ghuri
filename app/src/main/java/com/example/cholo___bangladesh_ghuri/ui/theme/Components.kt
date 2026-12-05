package com.example.cholo___bangladesh_ghuri.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cholo___bangladesh_ghuri.R

// Picks the English or Bangla text
fun t(isBangla: Boolean, en: String, bn: String): String = if (isBangla) bn else en

// Page wrapper: background, safe-area padding, scrolls when the keyboard opens
@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
        content = content
    )
}

val TitleFont = FontFamily(Font(R.font.natural_folklore))

// Top bar with the app name and backpack logo
@Composable
fun BrandHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 25.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Cholo", fontSize = 30.sp, color = CholoColors.accent, fontFamily = TitleFont, fontWeight = FontWeight.Normal)
            Text("BANGLADESH GHURI", fontSize = 9.sp, color = TextGrey, letterSpacing = 2.sp)
        }
        Image(
            painter = painterResource(R.drawable.cholo_backpack),
            contentDescription = null,
            modifier = Modifier.size(43.dp)
        )
    }
}

// White rounded card used on Language, Sign In / Create Account and Forgot Password
@Composable
fun AuthCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 23.dp)
            .shadow(9.dp, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .background(White)
            .padding(23.dp),
        content = content
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = CholoColors.accent)
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ErrorText(message: String) {
    if (message.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        Text(message, color = WarnColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Password rules shown under the password box, plus a heads-up when the user types a space
@Composable
fun PasswordRules(isBangla: Boolean, spaceWarning: Boolean) {
    Text(
        t(
            isBangla,
            "8–16 characters • include 0-9, A-Z and a special character • no spaces",
            "৮–১৬ অক্ষর • 0-9, A-Z ও একটি বিশেষ চিহ্ন থাকতে হবে • কোনো স্পেস নয়"
        ),
        fontSize = 11.sp,
        color = TextGrey,
        modifier = Modifier.padding(top = 6.dp)
    )
    if (spaceWarning) {
        Text(
            t(
                isBangla,
                "Heads-up: spaces are not allowed in the password.",
                "সতর্কতা: পাসওয়ার্ডে স্পেস ব্যবহার করা যাবে না।"
            ),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = WarnColor,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// Sign In / Create Account tab
@Composable
fun AuthTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CholoColors.accent else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) White else TextGrey
        )
    }
}

// Text box. The suggestion text keeps its grey color, the typed text is black.
@Composable
fun AuthInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: () -> Unit = {}
) {
    Column {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Background)
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(placeholder, fontSize = 13.sp, color = TextGrey)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = Color.Black),
                    cursorBrush = SolidColor(CholoColors.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    visualTransformation = if (isPassword && !showPassword)
                        PasswordVisualTransformation() else VisualTransformation.None,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (isPassword) {
                // Text-based toggle button instead of emojis
                Text(
                    if (showPassword) tr("Hide", "লুকান") else tr("Show", "দেখান"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CholoColors.accent,
                    modifier = Modifier
                        .clickable { onTogglePassword() }
                        .padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun HeaderActions() {
    val s = LocalSettings.current
    val line = CholoColors.text
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(CholoColors.soft)
                .clickable { s.updateDark(!s.isDark) },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(18.dp)) {
                drawCircle(line, style = Stroke(2.dp.toPx()))
                drawArc(line, 90f, 180f, true)
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, CholoColors.accent, RoundedCornerShape(10.dp))
                .background(CholoColors.soft)
                .clickable { s.updateBangla(!s.isBangla) }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (s.isBangla) "EN" else "বাং",
                color = CholoColors.accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}