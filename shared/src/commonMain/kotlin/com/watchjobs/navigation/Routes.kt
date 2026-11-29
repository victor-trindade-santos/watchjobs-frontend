package com.watchjobs.navigation

import com.watchjobs.Screen
import com.watchjobs.platform.PlatformKind
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

// Rotas por hash da versão web (o site roda num subcaminho do GitHub Pages, então nada de caminhos reais).
object Routes {
    const val LANDING = "#/"
    const val LOGIN = "#/login"
    const val SIGNUP = "#/cadastro"
    const val FORGOT_PASSWORD = "#/esqueci-senha"
    const val PRIVACY = "#/privacidade"
    const val TERMS = "#/termos"

    // Todas as telas do app logado compartilham uma rota só: a navegação interna continua por estado.
    const val APP = "#/app"
}

fun routeFor(screen: Screen): String = when (screen) {
    Screen.Landing -> Routes.LANDING
    is Screen.Login -> Routes.LOGIN
    Screen.Signup -> Routes.SIGNUP
    is Screen.ForgotPassword -> Routes.FORGOT_PASSWORD
    Screen.Privacy -> Routes.PRIVACY
    Screen.Terms -> Routes.TERMS
    else -> Routes.APP
}

// "#", "" e "#/login/" viram "#/" e "#/login", para comparar com routeFor.
fun normalizeRoute(route: String?): String = "#/" + route.orEmpty().trim().removePrefix("#").trim('/').lowercase()

// Rota do endereço -> tela pública. Rotas do app logado ou desconhecidas devolvem null (quem chama decide).
fun screenFor(route: String?): Screen? {
    return when (normalizeRoute(route).removePrefix("#/")) {
        "" -> Screen.Landing
        "login" -> Screen.Login()
        "cadastro" -> Screen.Signup
        "esqueci-senha" -> Screen.ForgotPassword()
        "privacidade" -> Screen.Privacy
        "termos" -> Screen.Terms
        else -> null
    }
}

fun Screen.isPublic(): Boolean = when (this) {
    Screen.Landing, is Screen.Login, Screen.Signup, is Screen.ForgotPassword, Screen.Privacy, Screen.Terms -> true
    else -> false
}

fun Screen.isLegal(): Boolean = this == Screen.Privacy || this == Screen.Terms

// Para onde ir sem sessão: a landing na web; o login no desktop e no Android (que não têm landing).
fun signedOutScreen(platform: PlatformKind): Screen =
    if (platform == PlatformKind.WEB) Screen.Landing else Screen.Login()

// Decisão depois da abertura. Logado: o app (a menos que o endereço peça uma página legal).
// Sem sessão: na web, a página do endereço (ou a landing); nas demais plataformas, o login.
fun decideStart(loggedIn: Boolean, platform: PlatformKind, route: String?, appScreen: Screen): Screen {
    val requested = if (platform == PlatformKind.WEB) screenFor(route) else null
    return when {
        loggedIn -> if (requested?.isLegal() == true) requested else appScreen
        platform == PlatformKind.WEB -> requested ?: Screen.Landing
        else -> Screen.Login()
    }
}

const val MIN_SPLASH_MILLIS = 600L

private val startMark = TimeSource.Monotonic.markNow()

fun monotonicMillis(): Long = startMark.elapsedNow().inWholeMilliseconds

// Roda o bloco e, se ele terminar rápido demais, espera o restante para a abertura não piscar.
suspend fun <T> withMinimumDuration(
    minMillis: Long = MIN_SPLASH_MILLIS,
    now: () -> Long = ::monotonicMillis,
    sleep: suspend (Long) -> Unit = { delay(it) },
    block: suspend () -> T
): T {
    val start = now()
    val result = block()
    val remaining = minMillis - (now() - start)
    if (remaining > 0) sleep(remaining)
    return result
}
