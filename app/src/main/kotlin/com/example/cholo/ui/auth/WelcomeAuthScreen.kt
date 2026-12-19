package com.example.cholo.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cholo.R
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.core.security.SessionManager
import com.example.cholo.ui.theme.CholoCardSurface
import com.example.cholo.ui.theme.CholoError
import com.example.cholo.ui.theme.CholoMintSurface
import com.example.cholo.ui.theme.CholoOnPrimary
import com.example.cholo.ui.theme.CholoOnSecondaryContainer
import com.example.cholo.ui.theme.CholoOnSurface
import com.example.cholo.ui.theme.CholoOnSurfaceVariant
import com.example.cholo.ui.theme.CholoOutlineVariant
import com.example.cholo.ui.theme.CholoPrimary
import com.example.cholo.ui.theme.CholoPrimaryDark
import com.example.cholo.ui.theme.CholoPrimaryLight
import com.example.cholo.ui.theme.CholoSurface
import com.example.cholo.ui.theme.CholoSurfaceContainer
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun WelcomeAuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = uiState.language
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onAuthSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CholoSurface)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Stitch-style Deep Forest Sage Gradient Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(CholoPrimaryDark, CholoPrimary, CholoPrimaryLight),
                    ),
                )
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    LanguageTogglePill(
                        selectedLanguage = lang,
                        onSelectLanguage = viewModel::setLanguage,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(CholoOnPrimary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Explore,
                        contentDescription = "Cholo",
                        tint = CholoOnPrimary,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = CholoStrings.brandTitle(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = CholoOnPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = CholoStrings.brandSubtitle(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CholoOnPrimary.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Auth Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = CholoCardSurface,
            border = BorderStroke(1.dp, CholoOutlineVariant),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Login / Sign-Up Segmented Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CholoSurfaceContainer)
                        .padding(4.dp),
                ) {
                    AuthTabButton(
                        title = CholoStrings.loginTab(lang),
                        selected = uiState.selectedTab == AuthTab.LOGIN,
                        onClick = { viewModel.selectTab(AuthTab.LOGIN) },
                        modifier = Modifier.weight(1f),
                    )
                    AuthTabButton(
                        title = CholoStrings.signUpTab(lang),
                        selected = uiState.selectedTab == AuthTab.SIGN_UP,
                        onClick = { viewModel.selectTab(AuthTab.SIGN_UP) },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (uiState.infoMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CholoMintSurface,
                        border = BorderStroke(1.dp, CholoOutlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = CholoPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = uiState.infoMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = CholoOnSecondaryContainer,
                            )
                        }
                    }
                }

                if (uiState.selectedTab == AuthTab.SIGN_UP) {
                    OutlinedTextField(
                        value = uiState.fullName,
                        onValueChange = viewModel::onFullNameChange,
                        label = { Text(CholoStrings.fullNameLabel(lang)) },
                        placeholder = { Text(CholoStrings.fullNamePlaceholder(lang)) },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    )
                }

                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChange,
                    label = { Text(CholoStrings.emailLabel(lang)) },
                    placeholder = { Text("tanvir@cholo.bd") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = { Text(CholoStrings.passwordLabel(lang)) },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            Icon(
                                imageVector = if (uiState.isPasswordVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = "Toggle password visibility",
                            )
                        }
                    },
                    visualTransformation = if (uiState.isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CholoError,
                    )
                }

                Button(
                    onClick = viewModel::submitEmailAuth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CholoPrimary,
                        contentColor = CholoOnPrimary,
                    ),
                ) {
                    Text(
                        text = if (uiState.selectedTab == AuthTab.LOGIN) {
                            CholoStrings.loginTab(lang)
                        } else {
                            CholoStrings.createAccountBtn(lang)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CholoOutlineVariant)
                    Text(
                        text = CholoStrings.orDivider(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = CholoOnSurfaceVariant,
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CholoOutlineVariant)
                }

                OutlinedButton(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val credentialManager = CredentialManager.create(context)
                                val googleIdOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(context.getString(R.string.default_web_client_id))
                                    .build()

                                val request = GetCredentialRequest.Builder()
                                    .addCredentialOption(googleIdOption)
                                    .build()

                                val result = credentialManager.getCredential(
                                    request = request,
                                    context = context,
                                )

                                val credential = result.credential
                                if (credential is CustomCredential &&
                                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                ) {
                                    val googleIdTokenCredential =
                                        GoogleIdTokenCredential.createFrom(credential.data)
                                    val firebaseCredential =
                                        GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                                    val authResult = FirebaseAuth.getInstance()
                                        .signInWithCredential(firebaseCredential)
                                        .await()
                                    val user = authResult.user
                                    if (user != null) {
                                        viewModel.onGoogleSignInSuccess(
                                            userId = user.uid,
                                            email = user.email ?: googleIdTokenCredential.id,
                                            name = user.displayName
                                                ?: googleIdTokenCredential.displayName
                                                ?: "Traveler",
                                        )
                                    } else {
                                        viewModel.onGoogleSignInError("Google sign-in failed: user is null.")
                                    }
                                } else {
                                    viewModel.onGoogleSignInError("Unexpected credential type.")
                                }
                            } catch (_: GetCredentialCancellationException) {
                                // User canceled the sign-in dialog
                            } catch (e: Exception) {
                                viewModel.onGoogleSignInError(
                                    e.localizedMessage ?: "Google Sign-In failed.",
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CholoOutlineVariant),
                ) {
                    Text(
                        text = CholoStrings.continueGoogle(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = CholoOnSurface,
                    )
                }

                TextButton(
                    onClick = viewModel::continueAsGuest,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = CholoStrings.continueGuest(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = CholoPrimary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun LanguageTogglePill(
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(CholoSurfaceContainer)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        listOf(SessionManager.LANG_EN to "EN", SessionManager.LANG_BN to "বাংলা").forEach { (code, label) ->
            val selected = selectedLanguage.equals(code, ignoreCase = true)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9999.dp))
                    .background(if (selected) CholoPrimary else CholoSurfaceContainer)
                    .clickable { onSelectLanguage(code) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) CholoOnPrimary else CholoOnSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AuthTabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CholoCardSurface else CholoSurfaceContainer)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) CholoPrimary else CholoOnSurfaceVariant,
        )
    }
}