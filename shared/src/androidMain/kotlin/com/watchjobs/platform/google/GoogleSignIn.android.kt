package com.watchjobs.platform.google

import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.watchjobs.BuildEnv
import com.watchjobs.data.local.AndroidPlatform

actual fun platformGoogleSignIn(): GoogleSignIn = AndroidGoogleSignIn()

// Android: Credential Manager com "Fazer login com o Google". O aud do token é o Web Client ID (serverClientId).
class AndroidGoogleSignIn : GoogleSignIn {
    override suspend fun signIn(): GoogleSignInResult {
        val clientId = BuildEnv.GOOGLE_WEB_CLIENT_ID
        if (clientId.isBlank()) return GoogleSignInResult.NotConfigured
        // O Credential Manager precisa de uma Activity para mostrar a folha de contas.
        val activity = AndroidPlatform.currentActivity ?: return GoogleSignInResult.Failed("Sem Activity ativa")
        return try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
                .build()
            val credential = CredentialManager.create(activity).getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                GoogleSignInResult.Token(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                GoogleSignInResult.Failed("Credencial inesperada")
            }
        } catch (ex: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (ex: GetCredentialException) {
            GoogleSignInResult.Failed(ex.message)
        } catch (ex: GoogleIdTokenParsingException) {
            GoogleSignInResult.Failed(ex.message)
        }
    }
}
