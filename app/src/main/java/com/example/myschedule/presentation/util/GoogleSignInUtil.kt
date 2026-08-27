package com.example.myschedule.presentation.util

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlin.coroutines.cancellation.CancellationException

suspend fun fetchGoogleIdToken(context: Context, webClientId: String): String? {
    return try {
        val credentialManager = CredentialManager.create(context)

        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        val result = credentialManager.getCredential(context = context, request = request)
        val googleCredential = GoogleIdTokenCredential.createFrom(result.credential.data)

        googleCredential.idToken
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }
}