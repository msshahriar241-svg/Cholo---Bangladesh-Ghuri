package com.example.cholo___bangladesh_ghuri.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cholo___bangladesh_ghuri.data.*
import com.example.cholo___bangladesh_ghuri.ui.theme.*

@Composable
fun ForgotPasswordScreen(
    isBangla: Boolean,
    userStore: LocalUserStore,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    var phone by rememberSaveable { mutableStateOf("") }
    var foundPhone by rememberSaveable { mutableStateOf<String?>(null) }
    var foundUsername by rememberSaveable { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var spaceWarning by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }

    val matchedPhone = foundPhone

    // Step 1: find the account by phone number
    fun findAccount() {
        val number = normalizePhone(phone)
        if (!PHONE_REGEX.matches(number)) {
            error = t(isBangla, "Enter a valid mobile number (example: 01712345678).", "সঠিক মোবাইল নম্বর দিন (যেমন: 01712345678)।")
            return
        }
        val account = userStore.findByPhone(number)
        if (account == null) {
            error = t(isBangla, "No account uses this phone number.", "এই ফোন নম্বরে কোনো অ্যাকাউন্ট নেই।")
        } else {
            foundPhone = number
            foundUsername = account.username
            error = ""
        }
    }

    // Step 2: save the new password right away
    fun resetPassword() {
        val pwError = passwordError(newPassword, isBangla)
        if (pwError != null) {
            error = pwError
            return
        }
        if (matchedPhone != null && userStore.resetPassword(matchedPhone, newPassword)) {
            Toast.makeText(
                context,
                t(isBangla, "Password reset. You can sign in now.", "পাসওয়ার্ড রিসেট হয়েছে। এখন সাইন ইন করতে পারেন।"),
                Toast.LENGTH_LONG
            ).show()
            onDone()
        } else {
            error = t(isBangla, "Could not reset the password. Try again.", "পাসওয়ার্ড রিসেট করা যায়নি। আবার চেষ্টা করুন।")
        }
    }

    ScreenColumn {
        BrandHeader()

        Spacer(Modifier.height(10.dp))

        AuthCard {
            Text(
                t(isBangla, "Reset Password", "পাসওয়ার্ড রিসেট"),
                fontSize = 26.sp, fontFamily = FontFamily.Serif, color = TextDark
            )
            Spacer(Modifier.height(5.dp))

            if (matchedPhone == null) {
                Text(
                    t(isBangla, "Enter the phone number you signed up with.", "যে ফোন নম্বর দিয়ে সাইন আপ করেছিলেন সেটি দিন।"),
                    fontSize = 13.sp, color = TextGrey
                )

                Spacer(Modifier.height(22.dp))

                AuthInput(
                    label = t(isBangla, "Phone Number", "ফোন নম্বর"),
                    value = phone,
                    onValueChange = { phone = it; error = "" },
                    placeholder = "01XXXXXXXXX",
                    keyboardType = KeyboardType.Phone
                )

                ErrorText(error)

                Spacer(Modifier.height(22.dp))

                PrimaryButton(t(isBangla, "Find My Account", "আমার অ্যাকাউন্ট খুঁজুন")) { findAccount() }
            } else {
                Text(
                    t(isBangla, "Account found: $foundUsername", "অ্যাকাউন্ট পাওয়া গেছে: $foundUsername"),
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextDark
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    t(isBangla, "Choose a new password.", "একটি নতুন পাসওয়ার্ড দিন।"),
                    fontSize = 13.sp, color = TextGrey
                )

                Spacer(Modifier.height(22.dp))

                AuthInput(
                    label = t(isBangla, "New Password", "নতুন পাসওয়ার্ড"),
                    value = newPassword,
                    onValueChange = { input ->
                        spaceWarning = input.any { it.isWhitespace() }
                        newPassword = cleanPassword(input)
                        error = ""
                    },
                    placeholder = t(isBangla, "Enter a new password", "নতুন পাসওয়ার্ড লিখুন"),
                    isPassword = true,
                    showPassword = showPassword,
                    onTogglePassword = { showPassword = !showPassword }
                )

                PasswordRules(isBangla, spaceWarning)

                ErrorText(error)

                Spacer(Modifier.height(22.dp))

                PrimaryButton(t(isBangla, "Reset Password", "পাসওয়ার্ড রিসেট করুন")) { resetPassword() }

                TextButton(onClick = { foundPhone = null; newPassword = ""; error = "" }) {
                    Text(t(isBangla, "Use another number", "অন্য নম্বর ব্যবহার করুন"), color = Sage)
                }
            }
        }
    }
}