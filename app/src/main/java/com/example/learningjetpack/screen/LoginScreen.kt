package com.example.learningjetpack.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import android.content.Context
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.launch


sealed interface GoogleTokenResult {
    data class Success(val idToken: String, val rawNonce: String) : GoogleTokenResult
    data object Cancelled : GoogleTokenResult
    data class Failure(val message: String) : GoogleTokenResult
}

suspend fun fetchGoogleIdToken(
    context: Context,
    webClientId: String
): GoogleTokenResult {
    val rawNonce = UUID.randomUUID().toString()
    val hashedNonce = MessageDigest.getInstance("SHA-256")
        .digest(rawNonce.toByteArray())
        .joinToString("") { "%02x".format(it) }

    val googleOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
        .setNonce(hashedNonce)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleOption)
        .build()

    return try {
        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(context = context, request = request)
        val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
        GoogleTokenResult.Success(idToken = credential.idToken, rawNonce = rawNonce)
    } catch (_: GetCredentialCancellationException) {
        GoogleTokenResult.Cancelled
    } catch (e: Exception) {
        GoogleTokenResult.Failure(e.message ?: "Google sign-in failed")
    }
}


@Composable
fun LoginScreen(webClientId: String,
                isLoading: Boolean,
                onTokenReady: (idToken: String, rawNonce: String) -> Unit,
                onError: (String) -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Button(onClick = {
                scope.launch {
                    when (val result = fetchGoogleIdToken(context, webClientId)) {
                        is GoogleTokenResult.Success -> onTokenReady(result.idToken, result.rawNonce)
                        is GoogleTokenResult.Cancelled -> Unit
                        is GoogleTokenResult.Failure -> onError(result.message)
                    }
                }
            }) {
                Text(text = "Log in with Google")
            }
        }
    }
}