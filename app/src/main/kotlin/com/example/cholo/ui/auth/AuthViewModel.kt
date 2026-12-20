package com.example.cholo.ui.auth

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.core.security.PasswordHasher
import com.example.cholo.core.security.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AuthTab { LOGIN, SIGN_UP }

data class AuthUiState(
    val language: String = SessionManager.LANG_EN,
    val selectedTab: AuthTab = AuthTab.LOGIN,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isAuthenticated: Boolean = false,
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val authPrefs = application.getSharedPreferences("cholo_local_accounts", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        AuthUiState(
            language = sessionManager.getLanguage(),
            isAuthenticated = sessionManager.isLoggedIn(),
        ),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.languageFlow.collect { lang ->
                _uiState.update { it.copy(language = lang) }
            }
        }
    }

    fun setLanguage(lang: String) {
        sessionManager.setLanguage(lang)
    }

    fun selectTab(tab: AuthTab) {
        _uiState.update { it.copy(selectedTab = tab, errorMessage = null, infoMessage = null) }
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun submitEmailAuth() {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password
        val lang = state.language

        if (email.isBlank() || !email.contains("@")) {
            _uiState.update {
                it.copy(
                    errorMessage = if (CholoStrings.isBn(lang)) {
                        "অনুগ্রহ করে সঠিক ইমেইল দিন।"
                    } else {
                        "Please enter a valid email address."
                    },
                )
            }
            return
        }
        if (password.length < 6) {
            _uiState.update {
                it.copy(
                    errorMessage = if (CholoStrings.isBn(lang)) {
                        "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
                    } else {
                        "Password must be at least 6 characters."
                    },
                )
            }
            return
        }

        if (state.selectedTab == AuthTab.SIGN_UP) {
            val trimmedName = state.fullName.trim()
            if (trimmedName.isBlank()) {
                _uiState.update {
                    it.copy(
                        errorMessage = if (CholoStrings.isBn(lang)) {
                            "অনুগ্রহ করে আপনার পুরো নাম লিখুন।"
                        } else {
                            "Please enter your full name."
                        },
                    )
                }
                return
            }
            val passwordHash = PasswordHasher.hashPassword(password.toCharArray())
            val userId = UUID.randomUUID().toString()
            authPrefs.edit()
                .putString("hash_$email", passwordHash)
                .putString("id_$email", userId)
                .putString("name_$email", trimmedName)
                .apply()

            _uiState.update {
                it.copy(
                    selectedTab = AuthTab.LOGIN,
                    password = "",
                    errorMessage = null,
                    infoMessage = CholoStrings.accountCreatedMsg(lang),
                    isAuthenticated = false,
                )
            }
        } else {
            val storedHash = authPrefs.getString("hash_$email", null)
            if (storedHash == null) {
                _uiState.update {
                    it.copy(
                        errorMessage = if (CholoStrings.isBn(lang)) {
                            "$email এর জন্য কোনো অ্যাকাউন্ট পাওয়া যায়নি। প্রথমে সাইন আপ করুন।"
                        } else {
                            "No account found for $email. Please sign up first."
                        },
                    )
                }
                return
            }
            val valid = PasswordHasher.verifyPassword(password.toCharArray(), storedHash)
            if (!valid) {
                _uiState.update {
                    it.copy(
                        errorMessage = if (CholoStrings.isBn(lang)) {
                            "পাসওয়ার্ড ভুল হয়েছে। আবার চেষ্টা করুন।"
                        } else {
                            "Incorrect password. Please try again."
                        },
                    )
                }
                return
            }
            val userId = authPrefs.getString("id_$email", UUID.randomUUID().toString())
                ?: UUID.randomUUID().toString()
            val storedName = authPrefs.getString("name_$email", null)
                ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
            val initials = SessionManager.computeInitials(storedName, email)
            sessionManager.saveSession(
                userId = userId,
                email = email,
                name = storedName,
                initials = initials,
            )
            _uiState.update {
                it.copy(
                    isAuthenticated = true,
                    errorMessage = null,
                    infoMessage = null,
                )
            }
        }
    }

    fun onGoogleSignInSuccess(userId: String, email: String, name: String) {
        val initials = SessionManager.computeInitials(name, email)
        sessionManager.saveSession(
            userId = userId,
            email = email,
            name = name,
            initials = initials,
        )
        _uiState.update {
            it.copy(
                isAuthenticated = true,
                errorMessage = null,
                infoMessage = null,
            )
        }
    }

    fun onGoogleSignInError(message: String) {
        _uiState.update {
            it.copy(
                errorMessage = message,
                infoMessage = null,
            )
        }
    }

    fun continueAsGuest() {
        sessionManager.saveSession(
            userId = "guest_user",
            email = "guest@cholo.bd",
            name = "Guest Traveler",
            initials = "GT",
        )
        _uiState.update { it.copy(isAuthenticated = true, errorMessage = null, infoMessage = null) }
    }
}