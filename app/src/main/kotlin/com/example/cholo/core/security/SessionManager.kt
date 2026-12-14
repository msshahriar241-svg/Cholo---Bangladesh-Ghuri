package com.example.cholo.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages encrypted local user session state and reactive app language using EncryptedSharedPreferences.
 */
class SessionManager(context: Context) {

    private val masterKey = MasterKey.Builder(context.applicationContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFS_FILE_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    init {
        val savedLang = prefs.getString(KEY_LANGUAGE, LANG_EN) ?: LANG_EN
        if (_languageFlow.value != savedLang && !languageInitialized) {
            _languageFlow.value = savedLang
        }
        languageInitialized = true
    }

    val languageFlow: StateFlow<String> = _languageFlow.asStateFlow()

    fun getLanguage(): String = _languageFlow.value

    fun setLanguage(lang: String) {
        val normalized = if (lang.equals(LANG_BN, ignoreCase = true)) LANG_BN else LANG_EN
        prefs.edit().putString(KEY_LANGUAGE, normalized).apply()
        _languageFlow.value = normalized
    }

    fun saveSession(
        userId: String,
        email: String,
        name: String = "",
        initials: String = "",
    ) {
        val resolvedName = name.trim().ifBlank {
            email.substringBefore("@").replaceFirstChar { it.uppercase() }
        }
        val resolvedInitials = initials.trim().ifBlank {
            computeInitials(resolvedName, email)
        }
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_NAME, resolvedName)
            .putString(KEY_USER_INITIALS, resolvedInitials)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
    }

    fun getLoggedInUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun getLoggedInEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    fun getLoggedInName(): String? = prefs.getString(KEY_USER_NAME, null)

    fun getLoggedInInitials(): String? = prefs.getString(KEY_USER_INITIALS, null)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun clearSession() {
        val currentLang = getLanguage()
        prefs.edit()
            .clear()
            .putString(KEY_LANGUAGE, currentLang)
            .apply()
    }

    companion object {
        const val LANG_EN = "en"
        const val LANG_BN = "bn"
        private const val PREFS_FILE_NAME = "cholo_secure_session"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_INITIALS = "user_initials"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_LANGUAGE = "app_language"

        @Volatile
        private var languageInitialized = false
        private val _languageFlow = MutableStateFlow(LANG_EN)

        fun computeInitials(fullName: String, email: String = ""): String {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts.first().first().uppercaseChar()}${parts.last().first().uppercaseChar()}"
                parts.size == 1 && parts[0].length >= 2 -> parts[0].take(2).uppercase()
                parts.size == 1 -> "${parts[0].first().uppercaseChar()}C"
                email.isNotBlank() -> email.take(2).uppercase()
                else -> "GT"
            }
        }
    }
}
