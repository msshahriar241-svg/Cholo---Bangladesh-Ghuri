package com.example.cholo___bangladesh_ghuri.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cholo___bangladesh_ghuri.R
import com.example.cholo___bangladesh_ghuri.data.*
import com.example.cholo___bangladesh_ghuri.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource

@Composable
fun AuthScreen(
    isBangla: Boolean,
    userStore: LocalUserStore,
    onAuthSuccess: (Session) -> Unit,
    onForgot: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val webClientId = stringResource(R.string.google_web_client_id)

    var isLogin by rememberSaveable { mutableStateOf(true) }
    var username by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    // Password uses plain remember so it is never written to saved state
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var spaceWarning by remember { mutableStateOf(false) }
    var googleLoading by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }

    fun switchMode(login: Boolean) {
        isLogin = login
        error = ""
        spaceWarning = false
    }

    // GOOGLE: opens the Google account chooser, then signs in (or creates the profile on first use)
    fun googleSignIn() {
        if (googleLoading) return
        googleLoading = true
        error = ""
        scope.launch {
            val result = signInWithGoogle(context, webClientId)
            googleLoading = false
            when (result) {
                is GoogleResult.Success -> {
                    Toast.makeText(
                        context,
                        t(isBangla, "Welcome, ${result.name}!", "স্বাগতম, ${result.name}!"),
                        Toast.LENGTH_SHORT
                    ).show()
                    onAuthSuccess(Session(result.name, result.email, "google"))
                }
                GoogleResult.Cancelled -> {
                    // User closed the chooser: nothing to show
                }
                GoogleResult.NoAccount -> error = t(
                    isBangla,
                    "No Google account found on this phone. Add one in Settings and try again.",
                    "এই ফোনে কোনো গুগল অ্যাকাউন্ট পাওয়া যায়নি। সেটিংসে যোগ করে আবার চেষ্টা করুন।"
                )
                GoogleResult.Failed -> error = t(
                    isBangla,
                    "Google sign-in failed. Check your internet and try again.",
                    "গুগল সাইন-ইন ব্যর্থ হয়েছে। ইন্টারনেট দেখে আবার চেষ্টা করুন।"
                )
            }
        }
    }

    // Sign In: username + password. Create Account: checks every rule, then saves on this phone.
    fun submit() {
        val name = username.trim()

        if (isLogin) {
            if (name.isEmpty() || password.isEmpty()) {
                error = t(isBangla, "Enter your username and password.", "ইউজারনেম ও পাসওয়ার্ড দিন।")
                return
            }
            val account = userStore.login(name, password)
            if (account == null) {
                error = t(isBangla, "Incorrect username or password.", "ইউজারনেম বা পাসওয়ার্ড ভুল।")
            } else {
                error = ""
                Toast.makeText(
                    context,
                    t(isBangla, "Welcome back, ${account.username}!", "স্বাগতম, ${account.username}!"),
                    Toast.LENGTH_SHORT
                ).show()
                onAuthSuccess(Session(account.username, account.phone, "local"))
            }
        } else {
            val phoneNumber = normalizePhone(phone)
            val pwError = passwordError(password, isBangla)

            error = when {
                name.length < 3 || name.any { it.isWhitespace() } -> t(
                    isBangla,
                    "Username must be at least 3 characters with no spaces.",
                    "ইউজারনেম কমপক্ষে ৩ অক্ষরের হতে হবে, স্পেস ছাড়া।"
                )
                !PHONE_REGEX.matches(phoneNumber) -> t(
                    isBangla,
                    "Enter a valid mobile number (example: 01712345678).",
                    "সঠিক মোবাইল নম্বর দিন (যেমন: 01712345678)।"
                )
                pwError != null -> pwError
                userStore.usernameTaken(name) -> t(
                    isBangla,
                    "This username is already taken.",
                    "এই ইউজারনেমটি আগেই নেওয়া হয়েছে।"
                )
                // One phone number = one user only
                userStore.phoneTaken(phoneNumber) -> t(
                    isBangla,
                    "This phone number already has an account. Sign in or reset your password.",
                    "এই ফোন নম্বরে আগেই অ্যাকাউন্ট আছে। সাইন ইন করুন বা পাসওয়ার্ড রিসেট করুন।"
                )
                else -> ""
            }

            if (error.isEmpty()) {
                if (userStore.signUp(name, phoneNumber, password)) {
                    Toast.makeText(
                        context,
                        t(isBangla, "Account created!", "অ্যাকাউন্ট তৈরি হয়েছে!"),
                        Toast.LENGTH_SHORT
                    ).show()
                    onAuthSuccess(Session(name, phoneNumber, "local"))
                } else {
                    error = t(isBangla, "Could not create the account. Try again.", "অ্যাকাউন্ট তৈরি করা যায়নি। আবার চেষ্টা করুন।")
                }
            }
        }
    }

    ScreenColumn {
        BrandHeader()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            ScenicIllustration(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(25.dp))
            )

            Column(modifier = Modifier.padding(start = 30.dp, top = 20.dp)) {
                Text(
                    t(isBangla, "Your Journey,", "আপনার ভ্রমণ,"),
                    fontSize = 34.sp, fontFamily = FontFamily.Serif, color = TextDark
                )
                Text(
                    t(isBangla, "Beautifully", "সুন্দরভাবে"),
                    fontSize = 34.sp, fontFamily = FontFamily.Serif, color = Sage
                )
                Text(
                    t(isBangla, "Planned.", "পরিকল্পিত।"),
                    fontSize = 34.sp, fontFamily = FontFamily.Serif, color = Sage
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    t(
                        isBangla,
                        "Discover Bangladesh, one journey\nat a time.",
                        "বাংলাদেশকে আবিষ্কার করুন,\nএকটি ভ্রমণ একবারে।"
                    ),
                    fontSize = 13.sp, color = TextDark, lineHeight = 20.sp
                )
            }
        }

        AuthCard(modifier = Modifier.offset(y = (-8).dp)) {
            // Sign In / Create Account tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(Background)
                    .padding(5.dp)
            ) {
                AuthTab(t(isBangla, "Sign In", "সাইন ইন"), isLogin, Modifier.weight(1f)) {
                    switchMode(true)
                }
                AuthTab(t(isBangla, "Create Account", "অ্যাকাউন্ট খুলুন"), !isLogin, Modifier.weight(1f)) {
                    switchMode(false)
                }
            }

            Spacer(Modifier.height(25.dp))

            Text(
                if (isLogin) t(isBangla, "Welcome Back", "স্বাগতম")
                else t(isBangla, "Join Cholo", "চলো-তে যোগ দিন"),
                fontSize = 26.sp, fontFamily = FontFamily.Serif, color = TextDark
            )

            Spacer(Modifier.height(5.dp))

            Text(
                if (isLogin) t(isBangla, "Sign in to continue your journey.", "আপনার ভ্রমণ চালিয়ে যেতে সাইন ইন করুন।")
                else t(isBangla, "Create an account and start exploring.", "অ্যাকাউন্ট খুলে ঘুরে দেখা শুরু করুন।"),
                fontSize = 13.sp, color = TextGrey
            )

            Spacer(Modifier.height(22.dp))

            AuthInput(
                label = t(isBangla, "Username", "ইউজারনেম"),
                value = username,
                onValueChange = { username = it; error = "" },
                placeholder = t(isBangla, "Enter your username", "আপনার ইউজারনেম লিখুন")
            )

            // Phone number is only needed when creating an account
            if (!isLogin) {
                Spacer(Modifier.height(17.dp))
                AuthInput(
                    label = t(isBangla, "Phone Number", "ফোন নম্বর"),
                    value = phone,
                    onValueChange = { phone = it; error = "" },
                    placeholder = "01XXXXXXXXX",
                    keyboardType = KeyboardType.Phone
                )
            }

            Spacer(Modifier.height(17.dp))

            AuthInput(
                label = t(isBangla, "Password", "পাসওয়ার্ড"),
                value = password,
                onValueChange = { input ->
                    if (isLogin) {
                        password = input
                    } else {
                        // Spaces are removed as the user types, with a heads-up
                        spaceWarning = input.any { it.isWhitespace() }
                        password = cleanPassword(input)
                    }
                    error = ""
                },
                placeholder = t(isBangla, "Enter your password", "আপনার পাসওয়ার্ড লিখুন"),
                isPassword = true,
                showPassword = showPassword,
                onTogglePassword = { showPassword = !showPassword }
            )

            if (!isLogin) {
                PasswordRules(isBangla, spaceWarning)
            }

            if (isLogin) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        t(isBangla, "Forgot Password?", "পাসওয়ার্ড ভুলে গেছেন?"),
                        color = Sage,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onForgot() }
                    )
                }
            }

            ErrorText(error)

            Spacer(Modifier.height(22.dp))

            PrimaryButton(
                if (isLogin) t(isBangla, "Sign In", "সাইন ইন")
                else t(isBangla, "Create Account", "অ্যাকাউন্ট খুলুন")
            ) { submit() }

            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(Modifier.weight(1f), color = Color(0xFFE7EAE5))
                Text(
                    "  " + t(isBangla, "OR CONTINUE WITH", "অথবা চালিয়ে যান") + "  ",
                    fontSize = 10.sp, color = TextGrey
                )
                HorizontalDivider(Modifier.weight(1f), color = Color(0xFFE7EAE5))
            }

            Spacer(Modifier.height(18.dp))

            OutlinedButton(
                onClick = { googleSignIn() },
                enabled = !googleLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("G", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4285F4))
                Spacer(Modifier.width(12.dp))
                Text(
                    if (googleLoading) t(isBangla, "Signing in...", "সাইন ইন হচ্ছে...")
                    else t(isBangla, "Continue with Google", "গুগল দিয়ে চালিয়ে যান"),
                    color = TextDark
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    if (isLogin) t(isBangla, "Don't have an account? ", "অ্যাকাউন্ট নেই? ")
                    else t(isBangla, "Already have an account? ", "আগেই অ্যাকাউন্ট আছে? "),
                    color = TextGrey, fontSize = 12.sp
                )
                Text(
                    if (isLogin) t(isBangla, "Sign Up", "সাইন আপ") else t(isBangla, "Sign In", "সাইন ইন"),
                    color = Sage,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { switchMode(!isLogin) }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                t(isBangla, "Explore More. Travel Better.", "আরও ঘুরুন। আরও ভালো ভ্রমণ করুন।"),
                fontSize = 14.sp, fontFamily = FontFamily.Serif, color = Sage
            )
            Text(
                "CHOLO  •  BANGLADESH GHURI",
                fontSize = 9.sp, color = TextGrey, letterSpacing = 1.5.sp
            )
        }
    }
}