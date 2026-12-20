package com.example.cholo___bangladesh_ghuri

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.example.cholo___bangladesh_ghuri.data.LocalUserStore
import com.example.cholo___bangladesh_ghuri.data.ai.GeminiClient
import com.example.cholo___bangladesh_ghuri.data.ai.TripAi
import com.example.cholo___bangladesh_ghuri.data.signOutGoogle
import com.example.cholo___bangladesh_ghuri.screens.AuthScreen
import com.example.cholo___bangladesh_ghuri.screens.ForgotPasswordScreen
import com.example.cholo___bangladesh_ghuri.screens.LanguageScreen
import com.example.cholo___bangladesh_ghuri.screens.MainAppScreen
import com.example.cholo___bangladesh_ghuri.screens.WelcomeScreen
import com.example.cholo___bangladesh_ghuri.ui.theme.AppSettings
import com.example.cholo___bangladesh_ghuri.ui.theme.CholoBangladeshGhuriTheme
import com.example.cholo___bangladesh_ghuri.ui.theme.LocalSettings
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        lifecycleScope.launch {
            val p = TripAi.plan(
                "Cox's Bazar",
                2,
                "low",
                "relaxed",
                "beach, food",
                listOf("Inani Beach", "Himchari", "Laboni Beach")
            )
            android.util.Log.d("AI", p.toString())
        }
        super.onCreate(savedInstanceState)
        setContent {
            val settings = remember { AppSettings(applicationContext) }
            CompositionLocalProvider(LocalSettings provides settings) {
                CholoBangladeshGhuriTheme(darkTheme = settings.isDark) {
                    CholoApp()
                }
            }
        }
    }
}

// Finds the Activity behind a Context (needed to close the app)
private fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

@Composable
fun CholoApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userStore = remember { LocalUserStore(context) }

    // SAVED SESSION: if someone was signed in last time, open the app on Main.
    // A Google session is only valid while Firebase is still signed in.
    val savedSession = remember { userStore.loadSession() }

    // Page history. The last item is the page on screen. Saved so it survives rotation.
    val backStack = rememberSaveable(
        saver = listSaver<SnapshotStateList<String>, String>(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) { mutableStateListOf(if (savedSession != null) "Main" else "Welcome") }

    var isBangla by rememberSaveable { mutableStateOf(false) }
    var username by rememberSaveable { mutableStateOf(savedSession?.username ?: "") }
    var contact by rememberSaveable { mutableStateOf(savedSession?.contact ?: "") }
    var provider by rememberSaveable { mutableStateOf(savedSession?.provider ?: "") }

    fun navigate(page: String) {
        if (backStack.last() != page) backStack.add(page)
    }

    // Clears the history so Back can't return to the sign-in pages after signing in
    fun resetTo(page: String) {
        backStack.clear()
        backStack.add(page)
    }

    // BACK BUTTON: go to the previous page; on the first page (Welcome or Main) close the app
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        else context.findActivity()?.finish()
    }

    BackHandler { goBack() }

    when (backStack.last()) {
        "Welcome" -> WelcomeScreen(
            isBangla = isBangla,
            onStart = { navigate("Language") }
        )

        // Tapping a language sets it and moves on, no Continue button
        "Language" -> LanguageScreen(
            onLanguageSelected = { bangla ->
                isBangla = bangla
                navigate("Auth")
            }
        )

        "Auth" -> AuthScreen(
            isBangla = isBangla,
            userStore = userStore,
            onAuthSuccess = { session ->
                username = session.username
                contact = session.contact
                provider = session.provider
                userStore.saveSession(session)
                resetTo("Main")
            },
            onForgot = { navigate("Forgot") }
        )

        "Forgot" -> ForgotPasswordScreen(
            isBangla = isBangla,
            userStore = userStore,
            onDone = { goBack() }
        )

        // Main app. The second line on the profile shows the phone (normal) or email (Google).
        else -> MainAppScreen(
            username = username,
            phone = contact,
            onLogout = {
                if (provider == "google") scope.launch { signOutGoogle(context) }
                userStore.clearSession()
                username = ""
                contact = ""
                provider = ""
                resetTo("Auth")
            }
        )
    }
}