package com.watchjobs.platform.google

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

sealed interface GoogleSignInResult {
    data class Token(val idToken: String) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult

    // Client ID vazio no build (BuildEnv).
    data object NotConfigured : GoogleSignInResult
    data class Failed(val message: String?) : GoogleSignInResult
}

// Obtém o ID token do Google; cada plataforma tem o seu fluxo (Credential Manager, Google Identity Services, navegador + PKCE).
interface GoogleSignIn {
    // Web: o botão oficial do Google é desenhado pelo GoogleButtonSlot, que entrega o resultado sozinho; signIn() não é chamado.
    val hostsButton: Boolean get() = false

    suspend fun signIn(): GoogleSignInResult
}

expect fun platformGoogleSignIn(): GoogleSignIn

// Reserva o espaço do botão oficial do Google na web (um elemento HTML sobre o canvas). Nas outras plataformas não desenha nada.
@Composable
expect fun GoogleButtonSlot(modifier: Modifier, onResult: (GoogleSignInResult) -> Unit)

const val DEMO_GOOGLE_EMAIL = "google.demo@watchjobs.com"
const val DEMO_GOOGLE_TOKEN_PREFIX = "demo-google-token:"

// Modo demonstração: não abre nada externo; o FakeBackendTransport entende o token "demo-google-token:<e-mail>".
class DemoGoogleSignIn(private val email: String = DEMO_GOOGLE_EMAIL) : GoogleSignIn {
    override suspend fun signIn(): GoogleSignInResult = GoogleSignInResult.Token(DEMO_GOOGLE_TOKEN_PREFIX + email)
}
