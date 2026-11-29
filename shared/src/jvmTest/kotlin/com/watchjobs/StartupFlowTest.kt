package com.watchjobs

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.watchjobs.data.dto.SigninRequest
import com.watchjobs.data.local.InMemoryKeyValueStore
import com.watchjobs.data.remote.FakeBackendTransport
import com.watchjobs.i18n.AppLanguage
import com.watchjobs.i18n.I18n
import com.watchjobs.navigation.withMinimumDuration
import com.watchjobs.platform.BrowserHistory
import com.watchjobs.platform.PlatformKind
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Histórico do navegador em memória: guarda as entradas e simula voltar/avançar.
private class FakeHistory(start: String) : BrowserHistory {
    private val entries = mutableListOf(start)
    private var index = 0
    private val listeners = mutableListOf<(String) -> Unit>()
    var pushes = 0
        private set

    override val route: String get() = entries[index]

    override fun push(route: String) {
        while (entries.size > index + 1) entries.removeAt(entries.lastIndex)
        entries += route
        index++
        pushes++
    }

    override fun replace(route: String) {
        entries[index] = route
    }

    override fun listen(onChange: (String) -> Unit): () -> Unit {
        listeners += onChange
        return { listeners -= onChange }
    }

    fun back() = go(index - 1)
    fun forward() = go(index + 1)

    private fun go(target: Int) {
        index = target
        listeners.toList().forEach { it(route) }
    }
}

@OptIn(ExperimentalTestApi::class)
class StartupFlowTest {
    @AfterTest
    fun resetLanguage() = I18n.apply(AppLanguage.PT)

    @Test
    fun splashWaitsTheMinimumOnlyWhenTheWorkIsFaster() = runBlocking {
        var clock = 0L
        val sleeps = mutableListOf<Long>()
        val sleep: suspend (Long) -> Unit = { sleeps += it; clock += it }

        val fast = withMinimumDuration(600, now = { clock }, sleep = sleep) { clock += 150; "fast" }
        assertEquals("fast", fast)
        assertEquals(listOf(450L), sleeps)

        withMinimumDuration(600, now = { clock }, sleep = sleep) { clock += 900 }
        assertEquals(listOf(450L), sleeps)
    }

    private fun ComposeUiTest.waitForTag(tag: String) =
        waitUntil(timeoutMillis = 15_000) { onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }

    private fun ComposeUiTest.waitForText(text: String) =
        waitUntil(timeoutMillis = 15_000) { onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun desktopWithoutSessionGoesFromSplashToLogin() = runDesktopComposeUiTest(width = 1280, height = 800) {
        val container = AppContainer(demoMode = true, platform = PlatformKind.DESKTOP, history = null)
        setContent { App(container) }
        waitForText("Bem-vindo de volta.")
        assertTrue(onAllNodesWithTag("landing").fetchSemanticsNodes().isEmpty())
        assertTrue(onAllNodesWithTag("authHome").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun webShowsLandingSyncsTheHashAndSignsOutBackToLanding() = runDesktopComposeUiTest(width = 1280, height = 900) {
        val history = FakeHistory("")
        val container = AppContainer(demoMode = true, platform = PlatformKind.WEB, history = history)
        setContent { App(container) }
        waitForTag("landing")
        // Sem hash, a landing mantém o endereço limpo (equivale a #/).
        assertEquals("", history.route)

        // Entrar: o endereço muda para #/login e o voltar/avançar do navegador funciona.
        onNodeWithTag("landingLogin").performClick()
        waitForText("Bem-vindo de volta.")
        assertEquals("#/login", history.route)
        history.back()
        waitForTag("landing")
        history.forward()
        waitForText("Bem-vindo de volta.")

        onNodeWithTag("loginEmail").performTextInput(FakeBackendTransport.DEMO_EMAIL)
        onNodeWithTag("loginPassword").performTextInput(FakeBackendTransport.DEMO_PASSWORD)
        onNodeWithTag("loginButton").performClick()
        waitForTag("userMenu")
        assertEquals("#/app", history.route)

        // Logado, voltar para uma página pública não sai do app.
        history.back()
        waitForIdle()
        assertTrue(onAllNodesWithTag("landing").fetchSemanticsNodes().isEmpty())
        assertEquals("#/app", history.route)

        onNodeWithTag("userMenu").performClick()
        onNodeWithTag("logoutButton").performClick()
        waitForTag("landing")
        waitForText("Você saiu da conta.")
        assertEquals("#/", history.route)
    }

    @Test
    fun webWithSessionSkipsTheLanding() = runDesktopComposeUiTest(width = 1280, height = 800) {
        val history = FakeHistory("#/")
        val container = AppContainer(demoMode = true, platform = PlatformKind.WEB, history = history)
        runBlocking { container.authRepository.signin(SigninRequest(FakeBackendTransport.DEMO_EMAIL, FakeBackendTransport.DEMO_PASSWORD)) }
        setContent { App(container) }
        waitForTag("userMenu")
        assertTrue(onAllNodesWithTag("landing").fetchSemanticsNodes().isEmpty())
        assertEquals("#/app", history.route)
    }

    @Test
    fun webReloadOnALegalRouteOpensThePageAndLanguageChoiceIsSaved() = runDesktopComposeUiTest(width = 1280, height = 900) {
        val store = InMemoryKeyValueStore()
        val history = FakeHistory("#/privacidade")
        val container = AppContainer(demoMode = true, store = store, platform = PlatformKind.WEB, history = history)
        setContent { App(container) }
        waitForTag("privacyPage")
        waitForText("Política de Privacidade")

        onNodeWithTag("languageEN").performClick()
        waitForText("Privacy Policy")
        assertEquals("EN", store.get("language"))

        onNodeWithTag("legalBack").performClick()
        waitForTag("landing")
        waitForText("Never lose track of a job")
        onNodeWithTag("footTerms").performScrollTo().performClick()
        waitForTag("termsPage")
        assertEquals("#/termos", history.route)
    }
}
