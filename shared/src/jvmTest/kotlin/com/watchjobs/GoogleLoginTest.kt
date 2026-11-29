package com.watchjobs

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.watchjobs.i18n.AppLanguage
import com.watchjobs.i18n.I18n
import com.watchjobs.platform.PlatformKind
import com.watchjobs.platform.google.DEMO_GOOGLE_EMAIL
import com.watchjobs.platform.google.DEMO_GOOGLE_TOKEN_PREFIX
import com.watchjobs.platform.google.GoogleCallback
import com.watchjobs.platform.google.GoogleOAuth
import com.watchjobs.platform.google.GoogleSignIn
import com.watchjobs.platform.google.GoogleSignInResult
import com.watchjobs.viewmodel.DeleteAccountViewModel
import com.watchjobs.viewmodel.GoogleSignInViewModel
import com.watchjobs.viewmodel.LoginViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeGoogleSignIn(var result: GoogleSignInResult) : GoogleSignIn {
    override suspend fun signIn(): GoogleSignInResult = result
}

private fun googleToken(email: String) = GoogleSignInResult.Token(DEMO_GOOGLE_TOKEN_PREFIX + email)

// Login com Google: ViewModels contra o FakeBackendTransport, fluxo OAuth do Desktop e telas no modo demo.
@OptIn(ExperimentalTestApi::class)
class GoogleLoginTest {
    @AfterTest
    fun resetLanguage() = I18n.apply(AppLanguage.PT)

    private suspend fun GoogleSignInViewModel.signInAndWait(): Boolean? {
        val outcome = CompletableDeferred<Boolean?>()
        signIn { newUser -> outcome.complete(newUser) }
        withTimeout(10_000) { state.first { !it.loading } }
        return if (outcome.isCompleted) outcome.await() else null
    }

    @Test
    fun tokenSignsInCreatesTheAccountOnceAndLinksAfterwards() = runBlocking {
        val container = AppContainer(demoMode = true)
        val viewModel = GoogleSignInViewModel(container.authRepository, FakeGoogleSignIn(googleToken("nova.pessoa@gmail.com")))

        assertEquals(true, viewModel.signInAndWait())
        assertTrue(container.authRepository.isLoggedIn())
        val user = container.authRepository.currentUser()
        assertEquals("nova.pessoa@gmail.com", user?.email)
        assertNull(user?.birthDate)
        assertFalse(user?.hasPassword ?: true)

        assertEquals(false, viewModel.signInAndWait())
    }

    @Test
    fun cancelledNotConfiguredFailedAndInvalidTokenShowTheRightMessage() = runBlocking {
        val container = AppContainer(demoMode = true)
        val google = FakeGoogleSignIn(GoogleSignInResult.Cancelled)
        val viewModel = GoogleSignInViewModel(container.authRepository, google)
        val strings = I18n.strings

        assertNull(viewModel.signInAndWait())
        assertNull(viewModel.state.value.error)
        assertFalse(container.authRepository.isLoggedIn())

        google.result = GoogleSignInResult.NotConfigured
        viewModel.signInAndWait()
        assertEquals(strings.googleNotConfigured, viewModel.state.value.error)

        google.result = GoogleSignInResult.Failed("boom")
        viewModel.signInAndWait()
        assertEquals(strings.googleUnavailable, viewModel.state.value.error)

        google.result = GoogleSignInResult.Token("token-que-nao-e-do-google")
        viewModel.signInAndWait()
        assertEquals(strings.invalidGoogleToken, viewModel.state.value.error)
        assertFalse(container.authRepository.isLoggedIn())
    }

    @Test
    fun passwordLoginOfAGoogleAccountExplainsTheGoogleRoute() = runBlocking {
        val container = AppContainer(demoMode = true)
        val email = "so.google@gmail.com"
        GoogleSignInViewModel(container.authRepository, FakeGoogleSignIn(googleToken(email))).signInAndWait()
        container.authRepository.logout()

        val login = LoginViewModel(container.authRepository, email)
        login.onPasswordChange("qualquer123")
        login.submit {}
        withTimeout(10_000) { login.state.first { !it.loading } }
        assertEquals(I18n.strings.accountUsesGoogle, login.state.value.error)
    }

    @Test
    fun deleteAccountOfAGoogleAccountAsksForTheEmail() = runBlocking {
        val container = AppContainer(demoMode = true)
        val email = "apagar.conta@gmail.com"
        GoogleSignInViewModel(container.authRepository, FakeGoogleSignIn(googleToken(email))).signInAndWait()

        val viewModel = DeleteAccountViewModel(container.authRepository)
        assertFalse(viewModel.state.value.hasPassword)
        viewModel.onConfirmedChange(true)

        viewModel.onEmailChange("outro@gmail.com")
        viewModel.submit {}
        withTimeout(10_000) { viewModel.state.first { !it.loading && it.error != null } }
        assertEquals("O e-mail digitado não confere com o da conta", viewModel.state.value.error)

        val deleted = CompletableDeferred<Unit>()
        viewModel.onEmailChange(email)
        viewModel.submit { deleted.complete(Unit) }
        withTimeout(10_000) { deleted.await() }
    }

    @Test
    fun oauthChallengeFollowsRfc7636AndTheAuthUrlCarriesPkceAndState() {
        assertEquals(
            "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
            GoogleOAuth.pkceChallenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk")
        )
        val url = GoogleOAuth.buildAuthUrl("cid.apps.googleusercontent.com", "http://127.0.0.1:5555", "st", "chal")
        assertTrue(url.startsWith(GoogleOAuth.AUTH_URL + "?"))
        listOf("code_challenge=chal", "code_challenge_method=S256", "state=st", "response_type=code", "redirect_uri=http%3A%2F%2F127.0.0.1%3A5555")
            .forEach { assertTrue(url.contains(it), "faltou $it em $url") }
    }

    @Test
    fun callbackIsOnlyAcceptedWithTheExpectedState() {
        assertEquals(GoogleCallback.Code("abc"), GoogleOAuth.parseCallback("state=ok&code=abc", "ok"))
        assertEquals(GoogleCallback.Invalid, GoogleOAuth.parseCallback("state=outro&code=abc", "ok"))
        assertEquals(GoogleCallback.Invalid, GoogleOAuth.parseCallback(null, "ok"))
        assertEquals(GoogleCallback.Denied("access_denied"), GoogleOAuth.parseCallback("state=ok&error=access_denied", "ok"))
        assertIs<GoogleCallback.Invalid>(GoogleOAuth.parseCallback("state=ok", "ok"))
    }

    @Test
    fun tokenRequestAndResponseUseTheIdToken() {
        val body = GoogleOAuth.tokenRequestBody("cid", "", "c", "v", "http://127.0.0.1:1")
        assertTrue(body.contains("grant_type=authorization_code") && body.contains("code_verifier=v"))
        assertFalse(body.contains("client_secret"))
        assertEquals("jwt", GoogleOAuth.parseIdToken("""{"access_token":"a","id_token":"jwt"}"""))
        assertNull(GoogleOAuth.parseIdToken("nao é json"))
    }

    private fun ComposeUiTest.waitForTag(tag: String) =
        waitUntil(timeoutMillis = 15_000) { onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }

    private fun ComposeUiTest.waitForText(text: String) =
        waitUntil(timeoutMillis = 15_000) { onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun loginAndSignupShowTheGoogleButtonWithTheDivider() = runDesktopComposeUiTest(width = 1280, height = 900) {
        val container = AppContainer(demoMode = true, platform = PlatformKind.DESKTOP, history = null)
        setContent { App(container) }
        waitForText("Bem-vindo de volta.")
        waitForTag("googleButton")
        onNodeWithTag("authDivider").assertExists()
        onNodeWithTag("googleButton").assertExists()

        onNodeWithTag("goToSignup").performScrollTo().performClick()
        waitForTag("signupButton")
        waitForTag("googleButton")
        onNodeWithTag("authDivider").assertExists()
    }

    @Test
    fun googleButtonInDemoEntersTheAppThenDeletesTheAccountByEmailAndPasswordLoginExplainsGoogle() =
        runDesktopComposeUiTest(width = 1280, height = 900) {
            val container = AppContainer(demoMode = true, platform = PlatformKind.DESKTOP, history = null)
            setContent { App(container) }
            waitForTag("googleButton")
            onNodeWithTag("googleButton").performScrollTo().performClick()
            waitForTag("userMenu")
            assertEquals(DEMO_GOOGLE_EMAIL, container.authRepository.currentUser()?.email)

            onNodeWithTag("userMenu").performClick()
            waitForTag("userMenu_DELETE_ACCOUNT")
            onNodeWithTag("userMenu_DELETE_ACCOUNT").performClick()
            waitForTag("deleteAccountEmail")
            assertTrue(onAllNodesWithTag("deleteAccountPassword").fetchSemanticsNodes().isEmpty())
            onNodeWithTag("deleteAccountEmail").performTextInput(DEMO_GOOGLE_EMAIL)
            onNodeWithTag("deleteAccountConfirm").performClick()
            onNodeWithTag("deleteAccountSubmit").performClick()
            waitForText("Bem-vindo de volta.")

            // Entrar de novo com o Google recria a conta, agora sem senha: o login por senha explica o caminho.
            onNodeWithTag("googleButton").performScrollTo().performClick()
            waitForTag("userMenu")
            onNodeWithTag("userMenu").performClick()
            onNodeWithTag("logoutButton").performClick()
            waitForText("Bem-vindo de volta.")
            onNodeWithTag("loginEmail").performTextInput(DEMO_GOOGLE_EMAIL)
            onNodeWithTag("loginPassword").performTextInput("qualquer123")
            onNodeWithTag("loginButton").performClick()
            waitForText("Esta conta usa o login com Google")
        }
}
