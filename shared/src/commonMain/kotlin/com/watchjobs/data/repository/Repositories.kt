package com.watchjobs.data.repository

import com.watchjobs.data.dto.AuthResponse
import com.watchjobs.data.dto.DeleteAccountRequest
import com.watchjobs.data.dto.DemoForgotResponse
import com.watchjobs.data.dto.ForgotPasswordRequest
import com.watchjobs.data.dto.GoogleAuthRequest
import com.watchjobs.data.dto.LogoutRequest
import com.watchjobs.data.dto.ResetPasswordRequest
import com.watchjobs.data.dto.SigninRequest
import com.watchjobs.data.dto.SignupRequest
import com.watchjobs.data.local.TokenStorage
import com.watchjobs.data.remote.ApiClient
import com.watchjobs.data.remote.ApiException
import com.watchjobs.data.remote.ApiJson
import com.watchjobs.data.remote.ApiRoutes
import kotlinx.serialization.encodeToString
import com.watchjobs.model.User

class GoogleLoginResult(val user: User, val newUser: Boolean)

class AuthRepository(
    private val api: ApiClient,
    private val tokenStorage: TokenStorage
) {
    suspend fun signin(request: SigninRequest): User {
        val response: AuthResponse = api.post(ApiRoutes.LOGIN, request)
        tokenStorage.save(response)
        return response.user
    }

    suspend fun signup(request: SignupRequest): User = api.post(ApiRoutes.REGISTER, request)

    // /auth/google cria a conta (201) ou entra/vincula (200); o ApiClient trata os dois como sucesso.
    suspend fun googleSignin(idToken: String): GoogleLoginResult {
        val response: AuthResponse = api.post(ApiRoutes.GOOGLE, GoogleAuthRequest(idToken))
        tokenStorage.save(response)
        return GoogleLoginResult(response.user, response.newUser)
    }

    suspend fun me(): User = api.get("/me")

    fun currentUser(): User? = tokenStorage.user()

    fun isLoggedIn(): Boolean = tokenStorage.hasValidSession()

    suspend fun logout() {
        try {
            if (tokenStorage.refreshToken() != null) {
                api.requestWithLatestBody("POST", "/auth/logout") {
                    tokenStorage.refreshToken()?.let { ApiJson.encodeToString(LogoutRequest(it)) }
                }
            }
        } catch (_: ApiException) {
            // A sessão local é limpa mesmo se o servidor já não reconhecer o token.
        } finally {
            tokenStorage.clear()
        }
    }

    suspend fun deleteAccount(password: String? = null, email: String? = null) {
        api.request("DELETE", "/me", ApiJson.encodeToString(DeleteAccountRequest(password, email)))
        tokenStorage.clear()
    }

    suspend fun forgotPassword(email: String): String? {
        val body = api.request("POST", "/password/forgot", ApiJson.encodeToString(ForgotPasswordRequest(email)))
        if (body.isBlank()) return null
        return runCatching { ApiJson.decodeFromString<DemoForgotResponse>(body).demoCode }.getOrNull()
    }

    suspend fun resetPassword(email: String, code: String, newPassword: String, confirmPassword: String) {
        api.request(
            "POST",
            "/password/reset",
            ApiJson.encodeToString(ResetPasswordRequest(email, code, newPassword, confirmPassword))
        )
    }
}

internal fun queryParam(query: String): String =
    if (query.isBlank()) "" else "?q=" + encodeQuery(query.trim())

// Codifica o texto da busca para a URL (UTF-8, sem depender de biblioteca de rede).
internal fun encodeQuery(value: String): String = buildString {
    value.encodeToByteArray().forEach { byte ->
        val c = byte.toInt().toChar()
        if (c.isLetterOrDigit() && byte >= 0 || c in "-_.~") {
            append(c)
        } else {
            append('%')
            append(HEX[(byte.toInt() shr 4) and 0x0F])
            append(HEX[byte.toInt() and 0x0F])
        }
    }
}

private const val HEX = "0123456789ABCDEF"
