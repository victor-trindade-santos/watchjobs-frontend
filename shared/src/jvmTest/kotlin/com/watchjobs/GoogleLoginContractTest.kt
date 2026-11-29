package com.watchjobs

import com.watchjobs.data.dto.AuthResponse
import com.watchjobs.data.local.InMemoryKeyValueStore
import com.watchjobs.data.local.TokenStorage
import com.watchjobs.data.remote.ApiClient
import com.watchjobs.data.remote.ApiException
import com.watchjobs.data.remote.ApiJson
import com.watchjobs.data.remote.HttpResult
import com.watchjobs.data.remote.HttpTransport
import com.watchjobs.data.repository.AuthRepository
import com.watchjobs.i18n.AppLanguage
import com.watchjobs.i18n.I18n
import com.watchjobs.model.Personal
import com.watchjobs.model.SetupRequirements
import com.watchjobs.platform.google.GoogleSignIn
import com.watchjobs.platform.google.GoogleSignInResult
import com.watchjobs.viewmodel.GoogleSignInViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// Contrato do login com Google contra respostas do backend (plano, seção 5), sem o FakeBackendTransport.
class GoogleLoginContractTest {
    private class Call(val method: String, val url: String, val body: String?)

    private class ScriptedTransport(private val reply: (Call) -> HttpResult) : HttpTransport {
        val calls = mutableListOf<Call>()
        override suspend fun send(method: String, url: String, headers: Map<String, String>, body: String?): HttpResult {
            val call = Call(method, url, body)
            calls += call
            return reply(call)
        }
    }

    private class FixedGoogleSignIn(var result: GoogleSignInResult) : GoogleSignIn {
        override suspend fun signIn(): GoogleSignInResult = result
    }

    private class Env(reply: (Call) -> HttpResult) {
        val transport = ScriptedTransport(reply)
        val storage = TokenStorage(InMemoryKeyValueStore(), ApiJson)
        val repository = AuthRepository(ApiClient(transport, storage, "http://test"), storage)
    }

    @AfterTest
    fun resetLanguage() = I18n.apply(AppLanguage.PT)

    private fun authJson(newUser: Boolean?, userExtras: String = """"birthDate": null, "hasPassword": false""") =
        """{"token":"access-google","refreshToken":"refresh-google","tokenType":"Bearer","expiresAt":"2030-01-01T12:00:00",""" +
            (if (newUser != null) """"newUser":$newUser,""" else "") +
            """"user":{"id":7,"firstName":"Maya","lastName":"","email":"maya@gmail.com",$userExtras}}"""

    private fun error(code: String, message: String = "erro") = """{"code":"$code","message":"$message"}"""

    private suspend fun GoogleSignInViewModel.signInAndWait(): Boolean? {
        val outcome = CompletableDeferred<Boolean?>()
        signIn { newUser -> outcome.complete(newUser) }
        withTimeout(10_000) { state.first { !it.loading } }
        return if (outcome.isCompleted) outcome.await() else null
    }

    @Test
    fun googleEndpointIsPublicSoA401NeitherRefreshesNorDropsTheSession() = runBlocking {
        val env = Env { call ->
            if (call.url.endsWith("/auth/google")) HttpResult(401, error("INVALID_GOOGLE_TOKEN")) else HttpResult(500, "")
        }
        env.storage.save(ApiJson.decodeFromString<AuthResponse>(authJson(false, """"hasPassword": true""")))

        val failure = assertFailsWith<ApiException> { env.repository.googleSignin("jwt-invalido") }

        assertEquals("INVALID_GOOGLE_TOKEN", failure.error.code)
        assertEquals(listOf("http://test/auth/google"), env.transport.calls.map { it.url })
        assertEquals("access-google", env.storage.token())
        assertEquals("refresh-google", env.storage.refreshToken())
    }

    @Test
    fun backendErrorsOfTheGoogleEndpointBecomeLocalizedMessagesAndNoSession() = runBlocking {
        val cases = listOf(
            Triple(403, "GOOGLE_EMAIL_NOT_VERIFIED", { I18n.strings.googleEmailNotVerified }),
            Triple(401, "INVALID_GOOGLE_TOKEN", { I18n.strings.invalidGoogleToken }),
            Triple(503, "SERVICE_UNAVAILABLE", { I18n.strings.googleUnavailable })
        )
        for (language in listOf(AppLanguage.PT, AppLanguage.EN)) {
            I18n.apply(language)
            for ((status, code, expected) in cases) {
                val env = Env { HttpResult(status, error(code, "mensagem crua do servidor")) }
                val viewModel = GoogleSignInViewModel(env.repository, FixedGoogleSignIn(GoogleSignInResult.Token("jwt")))

                assertNull(viewModel.signInAndWait(), "$code não deve concluir o login")

                assertEquals(expected(), viewModel.state.value.error, "$code em $language")
                assertNotEquals("mensagem crua do servidor", viewModel.state.value.error)
                assertNull(env.storage.token())
            }
        }
    }

    @Test
    fun status201WithExplicitNullsCreatesTheSessionAndStatus200WithoutNewUserIsNotNew() = runBlocking {
        val created = Env { HttpResult(201, authJson(newUser = true)) }
        val viewModel = GoogleSignInViewModel(created.repository, FixedGoogleSignIn(GoogleSignInResult.Token("jwt")))

        assertEquals(true, viewModel.signInAndWait())
        val user = created.storage.user()
        assertNull(user?.birthDate)
        assertFalse(user?.hasPassword ?: true)
        assertEquals("refresh-google", created.storage.refreshToken())
        assertEquals("""{"idToken":"jwt"}""", created.transport.calls.single().body)

        val linked = Env { HttpResult(200, authJson(newUser = null, userExtras = """"birthDate": "1990-05-17"""")) }
        val second = GoogleSignInViewModel(linked.repository, FixedGoogleSignIn(GoogleSignInResult.Token("jwt")))
        assertEquals(false, second.signInAndWait())
        assertTrue(linked.storage.user()?.hasPassword ?: false)
    }

    @Test
    fun cancellationFromTheWebButtonIsSilentAndATokenSignsIn() = runBlocking {
        val env = Env { HttpResult(200, authJson(newUser = false)) }
        val viewModel = GoogleSignInViewModel(env.repository, FixedGoogleSignIn(GoogleSignInResult.Cancelled))

        viewModel.onResult(GoogleSignInResult.Cancelled) { error("não deveria concluir") }
        withTimeout(10_000) { viewModel.state.first { !it.loading } }
        assertNull(viewModel.state.value.error)
        assertTrue(env.transport.calls.isEmpty())

        val done = CompletableDeferred<Boolean>()
        viewModel.onResult(GoogleSignInResult.Token("jwt")) { done.complete(it) }
        withTimeout(10_000) { done.await() }
        assertEquals("access-google", env.storage.token())
    }

    @Test
    fun deleteAccountSendsOnlyThePasswordOrOnlyTheEmail() = runBlocking {
        val env = Env { HttpResult(204, "") }

        env.repository.deleteAccount(password = "Senha#123")
        env.repository.deleteAccount(email = "maya@gmail.com")

        val bodies = env.transport.calls.map { Json.parseToJsonElement(requireNotNull(it.body)).jsonObject }
        assertEquals(setOf("password"), bodies[0].keys)
        assertEquals(setOf("email"), bodies[1].keys)
        assertTrue(env.transport.calls.all { it.method == "DELETE" && it.url == "http://test/me" })
    }

    @Test
    fun profileJsonWithNullBirthDateAndOldBackendsWithoutTheRequirementDecode() {
        val personal = ApiJson.decodeFromString<Personal>("""{"firstName":"Maya","birthDate":null,"objective":null}""")
        assertNull(personal.birthDate)

        assertTrue(ApiJson.decodeFromString<SetupRequirements>("""{"summary":true}""").birthDate)
        assertFalse(ApiJson.decodeFromString<SetupRequirements>("""{"summary":true,"birthDate":false}""").birthDate)
    }
}
