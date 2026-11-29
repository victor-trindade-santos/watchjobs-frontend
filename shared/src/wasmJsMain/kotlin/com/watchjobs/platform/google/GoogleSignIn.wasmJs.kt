@file:OptIn(ExperimentalWasmJsInterop::class)

package com.watchjobs.platform.google

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.watchjobs.BuildEnv
import com.watchjobs.i18n.I18n
import com.watchjobs.ui.theme.ThemeMode
import com.watchjobs.ui.theme.WatchJobsColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

actual fun platformGoogleSignIn(): GoogleSignIn = WebGoogleSignIn()

// Web: o botão oficial do Google Identity Services é desenhado pelo GoogleButtonSlot; um clique programático não atravessa o iframe do GIS.
class WebGoogleSignIn : GoogleSignIn {
    override val hostsButton: Boolean get() = BuildEnv.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    override suspend fun signIn(): GoogleSignInResult =
        if (BuildEnv.GOOGLE_WEB_CLIENT_ID.isBlank()) GoogleSignInResult.NotConfigured else GoogleSignInResult.Failed("Use o botão do Google")
}

private const val GIS_WAIT_STEP_MS = 100L
private const val GIS_WAIT_MAX_STEPS = 100

// O callback do GIS é global: guarda quem está ouvindo agora (a tela aberta) e inicializa o GIS uma vez só.
private var listener: ((GoogleSignInResult) -> Unit)? = null
private var initializedClientId: String? = null

private fun deliverCredential(credential: String) {
    listener?.invoke(if (credential.isBlank()) GoogleSignInResult.Failed(null) else GoogleSignInResult.Token(credential))
}

@Composable
actual fun GoogleButtonSlot(modifier: Modifier, onResult: (GoogleSignInResult) -> Unit) {
    val clientId = BuildEnv.GOOGLE_WEB_CLIENT_ID
    val currentOnResult by rememberUpdatedState(onResult)
    val density = LocalDensity.current.density
    var bounds by remember { mutableStateOf<IntArray?>(null) }
    var ready by remember { mutableStateOf(false) }
    val host = remember { createOverlay() }
    val dark = WatchJobsColors.mode == ThemeMode.DARK
    val language = I18n.language.tag

    DisposableEffect(Unit) {
        listener = { result -> currentOnResult(result) }
        onDispose {
            listener = null
            removeOverlay(host)
        }
    }

    // O script do GIS carrega de forma assíncrona: espera até 10 s antes de desistir.
    LaunchedEffect(clientId) {
        var steps = 0
        while (!gisAvailable() && steps < GIS_WAIT_MAX_STEPS) {
            delay(GIS_WAIT_STEP_MS)
            steps++
        }
        if (!gisAvailable()) {
            currentOnResult(GoogleSignInResult.Failed("Google Identity Services não carregou"))
            return@LaunchedEffect
        }
        if (initializedClientId != clientId) {
            gisInitialize(clientId) { credential -> deliverCredential(credential.toString()) }
            initializedClientId = clientId
        }
        ready = true
    }

    val box = bounds
    LaunchedEffect(ready, box?.toList(), dark, language) {
        if (!ready || box == null) return@LaunchedEffect
        val width = (box[2] / density).roundToInt().coerceIn(MIN_BUTTON_WIDTH, MAX_BUTTON_WIDTH)
        val left = box[0] / density + ((box[2] / density) - width) / 2
        placeOverlay(host, left.toDouble(), (box[1] / density).toDouble(), width, BUTTON_HEIGHT, if (dark) "filled_black" else "outline", language)
    }

    Box(
        modifier.fillMaxWidth().height(BUTTON_HEIGHT.dp).onGloballyPositioned { coordinates ->
            val rect = coordinates.boundsInWindow()
            bounds = intArrayOf(rect.left.roundToInt(), rect.top.roundToInt(), rect.width.roundToInt(), rect.height.roundToInt())
        }
    )
}

private const val BUTTON_HEIGHT = 40
private const val MIN_BUTTON_WIDTH = 200
private const val MAX_BUTTON_WIDTH = 400

private fun gisAvailable(): Boolean =
    js("typeof google !== 'undefined' && !!google.accounts && !!google.accounts.id")

private fun gisInitialize(clientId: String, callback: (JsString) -> Unit): Unit =
    js("google.accounts.id.initialize({ client_id: clientId, ux_mode: 'popup', callback: function (response) { callback(response.credential || ''); } })")

private fun createOverlay(): JsAny =
    js("(function () { var el = document.createElement('div'); el.setAttribute('data-testid', 'googleButtonOverlay'); el.style.position = 'fixed'; el.style.zIndex = '1000'; el.style.display = 'none'; document.body.appendChild(el); return el; })()")

private fun removeOverlay(host: JsAny): Unit =
    js("(function () { if (host.parentNode) host.parentNode.removeChild(host); })()")

// Posição em pixels CSS (o canvas do Compose ocupa a janela inteira); renderButton redesenha o botão com o tema e o idioma atuais.
private fun placeOverlay(host: JsAny, left: Double, top: Double, width: Int, height: Int, theme: String, locale: String): Unit =
    js("(function () { host.style.left = left + 'px'; host.style.top = top + 'px'; host.style.width = width + 'px'; host.style.height = height + 'px'; host.style.display = 'block'; host.innerHTML = ''; google.accounts.id.renderButton(host, { type: 'standard', theme: theme, size: 'large', text: 'continue_with', shape: 'rectangular', logo_alignment: 'left', width: width, locale: locale }); })()")
