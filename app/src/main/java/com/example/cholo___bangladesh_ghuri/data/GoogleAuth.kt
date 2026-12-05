package com.example.cholo___bangladesh_ghuri.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException

// Possible results of tapping "Continue with Google"
sealed interface GoogleResult {
    data class Success(val name: String, val email: String) : GoogleResult
    data object Cancelled : GoogleResult
    data object NoAccount : GoogleResult
    data object Failed : GoogleResult
}

// GOOGLE SIGN-IN: opens the Google account chooser and returns the chosen account.
// context must be the Activity context.
suspend fun signInWithGoogle(context: Context, webClientId: String): GoogleResult {
    return try {
        val option = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val response = CredentialManager.create(context).getCredential(context, request)
        val credential = response.credential

        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val google = GoogleIdTokenCredential.createFrom(credential.data)
            val email = google.id
            val name = google.displayName ?: email.substringBefore('@')
            GoogleResult.Success(name, email)
        } else {
            GoogleResult.Failed
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        GoogleResult.Cancelled
    } catch (e: NoCredentialException) {
        GoogleResult.NoAccount
    } catch (e: Exception) {
        GoogleResult.Failed
    }
}

// Clears the saved Google credential state on sign out
suspend fun signOutGoogle(context: Context) {
    try {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    } catch (e: Exception) {
        // Nothing to clear
    }
}