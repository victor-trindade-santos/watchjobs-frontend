package com.watchjobs

import com.watchjobs.data.local.InMemoryKeyValueStore
import com.watchjobs.i18n.AppLanguage
import com.watchjobs.i18n.I18n
import com.watchjobs.i18n.LanguagePreference
import com.watchjobs.i18n.languageForTag
import com.watchjobs.navigation.Routes
import com.watchjobs.navigation.decideStart
import com.watchjobs.navigation.routeFor
import com.watchjobs.navigation.screenFor
import com.watchjobs.navigation.signedOutScreen
import com.watchjobs.platform.PlatformKind
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LanguageAndRoutesTest {
    @AfterTest
    fun resetLanguage() = I18n.apply(AppLanguage.PT)

    @Test
    fun initialLanguageFollowsTheSystemAndFallsBackToPortuguese() {
        assertEquals(AppLanguage.EN, languageForTag("en-US"))
        assertEquals(AppLanguage.EN, languageForTag("EN"))
        assertEquals(AppLanguage.PT, languageForTag("pt-BR"))
        assertEquals(AppLanguage.PT, languageForTag("es-ES"))
        assertEquals(AppLanguage.PT, languageForTag(null))
    }

    @Test
    fun savedChoiceWinsOverTheSystemLanguage() {
        val store = InMemoryKeyValueStore()
        assertEquals(AppLanguage.EN, LanguagePreference(store) { "en-GB" }.get())

        LanguagePreference(store) { "en-GB" }.set(AppLanguage.PT)
        assertEquals("PT", store.get("language"))
        assertEquals(AppLanguage.PT, I18n.language)

        LanguagePreference(store) { "en-GB" }.applySaved()
        assertEquals(AppLanguage.PT, I18n.language)
        assertEquals("Bem-vindo de volta.", I18n.strings.loginTitle)
    }

    @Test
    fun publicScreensAndRoutesMapBothWays() {
        val pairs = listOf(
            Screen.Landing to Routes.LANDING,
            Screen.Login() to Routes.LOGIN,
            Screen.Signup to Routes.SIGNUP,
            Screen.ForgotPassword() to Routes.FORGOT_PASSWORD,
            Screen.Privacy to Routes.PRIVACY,
            Screen.Terms to Routes.TERMS
        )
        pairs.forEach { (screen, route) ->
            assertEquals(route, routeFor(screen))
            assertEquals(screen, screenFor(route))
        }
        assertEquals(Routes.APP, routeFor(Screen.Board))
        assertEquals(Screen.Landing, screenFor(""))
        assertEquals(Screen.Landing, screenFor("#"))
        assertEquals(Screen.Login(), screenFor("#/login/"))
        assertNull(screenFor(Routes.APP))
        assertNull(screenFor("#/nao-existe"))
    }

    @Test
    fun startDecisionDependsOnPlatformSessionAndAddress() {
        val app = Screen.Board
        // Web: sem sessão abre a página do endereço (ou a landing); logado pula a landing.
        assertEquals(Screen.Landing, decideStart(false, PlatformKind.WEB, "", app))
        assertEquals(Screen.Login(), decideStart(false, PlatformKind.WEB, "#/login", app))
        assertEquals(Screen.Landing, decideStart(false, PlatformKind.WEB, "#/app", app))
        assertEquals(app, decideStart(true, PlatformKind.WEB, "#/", app))
        assertEquals(app, decideStart(true, PlatformKind.WEB, "#/login", app))
        assertEquals(Screen.Privacy, decideStart(true, PlatformKind.WEB, "#/privacidade", app))
        // Desktop e Android: sem landing.
        assertEquals(Screen.Login(), decideStart(false, PlatformKind.DESKTOP, "#/", app))
        assertEquals(Screen.Login(), decideStart(false, PlatformKind.ANDROID, null, app))
        assertEquals(app, decideStart(true, PlatformKind.ANDROID, null, app))

        assertEquals(Screen.Landing, signedOutScreen(PlatformKind.WEB))
        assertEquals(Screen.Login(), signedOutScreen(PlatformKind.DESKTOP))
        assertEquals(Screen.Login(), signedOutScreen(PlatformKind.ANDROID))
    }
}
