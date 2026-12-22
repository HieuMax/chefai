package com.chefai.cooking.presentation.profile

import android.annotation.SuppressLint
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

sealed interface GoogleSignInResult {
    data class Success(val idToken: String) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data object Failed : GoogleSignInResult
}

/** Shows Google's account picker; needs an Activity [context]. The token is only passed on, never stored. */
suspend fun requestGoogleIdToken(context: Context): GoogleSignInResult {
    val clientId = context.webClientId() ?: return GoogleSignInResult.Failed
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
        .build()
    return try {
        val credential = CredentialManager.create(context).getCredential(context, request).credential
        if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            GoogleSignInResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
        } else {
            GoogleSignInResult.Failed
        }
    } catch (_: GetCredentialCancellationException) {
        GoogleSignInResult.Cancelled
    } catch (_: GetCredentialException) {
        GoogleSignInResult.Failed
    }
}

/** Generated from google-services.json, so it does not exist in builds without Firebase. */
@SuppressLint("DiscouragedApi")
private fun Context.webClientId(): String? =
    resources.getIdentifier("default_web_client_id", "string", packageName).takeIf { it != 0 }?.let(::getString)
