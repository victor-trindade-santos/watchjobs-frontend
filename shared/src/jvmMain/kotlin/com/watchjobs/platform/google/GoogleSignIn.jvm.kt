package com.watchjobs.platform.google

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import com.watchjobs.BuildEnv
import com.watchjobs.i18n.I18n
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.awt.Desktop
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.util.Base64
import kotlin.time.Duration.Companion.minutes

actual fun platformGoogleSignIn(): GoogleSignIn = DesktopGoogleSignIn()

// Resultado do redirect do Google para o servidor loopback.
internal sealed interface GoogleCallback {
    data class Code(val code: String) : GoogleCallback
    data class Denied(val error: String) : GoogleCallback

    // State diferente do enviado, ou pedido que não é o redirect (ex.: /favicon.ico): ignorado.
    data object Invalid : GoogleCallback
}

// Funções puras do fluxo OAuth (código + PKCE S256) para app Desktop, separadas para teste.
internal object GoogleOAuth {
    const val AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth"
    const val TOKEN_URL = "https://oauth2.googleapis.com/token"

    private val random = SecureRandom()

    fun randomUrlSafe(bytes: Int): String {
        val buffer = ByteArray(bytes)
        random.nextBytes(buffer)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer)
    }

    fun pkceChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }

    fun buildAuthUrl(clientId: String, redirectUri: String, state: String, codeChallenge: String): String {
        val params = listOf(
            "client_id" to clientId,
            "redirect_uri" to redirectUri,
            "response_type" to "code",
            "scope" to "openid email profile",
            "code_challenge" to codeChallenge,
            "code_challenge_method" to "S256",
            "state" to state
        )
        return AUTH_URL + "?" + formEncode(params)
    }

    // rawQuery: o que vem depois do "?" no pedido que o navegador fez ao servidor loopback.
    fun parseCallback(rawQuery: String?, expectedState: String): GoogleCallback {
        val params = rawQuery.orEmpty().split("&").filter { it.isNotEmpty() }.associate { pair ->
            val key = pair.substringBefore("=")
            val value = pair.substringAfter("=", "")
            URLDecoder.decode(key, Charsets.UTF_8) to URLDecoder.decode(value, Charsets.UTF_8)
        }
        if (params["state"] != expectedState) return GoogleCallback.Invalid
        params["error"]?.let { return GoogleCallback.Denied(it) }
        val code = params["code"]
        return if (code.isNullOrBlank()) GoogleCallback.Invalid else GoogleCallback.Code(code)
    }

    fun tokenRequestBody(clientId: String, clientSecret: String, code: String, verifier: String, redirectUri: String): String =
        formEncode(
            buildList {
                add("client_id" to clientId)
                // O secret de app Desktop não é confidencial, mas o Google o exige no endpoint de token.
                if (clientSecret.isNotBlank()) add("client_secret" to clientSecret)
                add("code" to code)
                add("code_verifier" to verifier)
                add("redirect_uri" to redirectUri)
                add("grant_type" to "authorization_code")
            }
        )

    fun parseIdToken(responseBody: String): String? =
        runCatching { Json.parseToJsonElement(responseBody).jsonObject["id_token"]?.jsonPrimitive?.content }.getOrNull()

    private fun formEncode(params: List<Pair<String, String>>): String = params.joinToString("&") { (key, value) ->
        URLEncoder.encode(key, Charsets.UTF_8) + "=" + URLEncoder.encode(value, Charsets.UTF_8).replace("+", "%20")
    }
}

// Desktop (sem webview): abre o navegador do sistema e recebe o redirect em http://127.0.0.1:<porta>.
class DesktopGoogleSignIn : GoogleSignIn {
    private val http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()

    override suspend fun signIn(): GoogleSignInResult = withContext(Dispatchers.IO) {
        val clientId = BuildEnv.GOOGLE_DESKTOP_CLIENT_ID
        if (clientId.isBlank()) return@withContext GoogleSignInResult.NotConfigured
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            return@withContext GoogleSignInResult.Failed("Navegador do sistema indisponível")
        }

        val state = GoogleOAuth.randomUrlSafe(24)
        val verifier = GoogleOAuth.randomUrlSafe(48)
        val callback = CompletableDeferred<GoogleCallback>()
        val server = try {
            HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0)
        } catch (ex: java.io.IOException) {
            return@withContext GoogleSignInResult.Failed(ex.message)
        }
        server.createContext("/") { exchange ->
            val result = GoogleOAuth.parseCallback(exchange.requestURI.rawQuery, state)
            when (result) {
                GoogleCallback.Invalid -> respond(exchange, 400, I18n.strings.googleDesktopInvalid)
                is GoogleCallback.Denied -> respond(exchange, 200, I18n.strings.googleDesktopCancelled)
                is GoogleCallback.Code -> respond(exchange, 200, I18n.strings.googleDesktopDone)
            }
            if (result != GoogleCallback.Invalid) callback.complete(result)
        }
        server.start()
        try {
            val redirectUri = "http://127.0.0.1:${server.address.port}"
            val url = GoogleOAuth.buildAuthUrl(clientId, redirectUri, state, GoogleOAuth.pkceChallenge(verifier))
            try {
                Desktop.getDesktop().browse(URI(url))
            } catch (ex: Exception) {
                return@withContext GoogleSignInResult.Failed(ex.message)
            }
            when (val result = withTimeoutOrNull(3.minutes) { callback.await() }) {
                null -> GoogleSignInResult.Failed("Tempo esgotado")
                is GoogleCallback.Denied -> if (result.error == "access_denied") GoogleSignInResult.Cancelled else GoogleSignInResult.Failed(result.error)
                is GoogleCallback.Code -> exchangeCode(clientId, result.code, verifier, redirectUri)
                GoogleCallback.Invalid -> GoogleSignInResult.Failed(null)
            }
        } finally {
            server.stop(0)
        }
    }

    private fun exchangeCode(clientId: String, code: String, verifier: String, redirectUri: String): GoogleSignInResult {
        val body = GoogleOAuth.tokenRequestBody(clientId, BuildEnv.GOOGLE_DESKTOP_CLIENT_SECRET, code, verifier, redirectUri)
        val request = HttpRequest.newBuilder(URI.create(GoogleOAuth.TOKEN_URL))
            .timeout(Duration.ofSeconds(30))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build()
        return try {
            val response = http.send(request, HttpResponse.BodyHandlers.ofString())
            val idToken = if (response.statusCode() in 200..299) GoogleOAuth.parseIdToken(response.body()) else null
            if (idToken.isNullOrBlank()) GoogleSignInResult.Failed("Resposta inesperada do Google (${response.statusCode()})") else GoogleSignInResult.Token(idToken)
        } catch (ex: java.io.IOException) {
            GoogleSignInResult.Failed(ex.message)
        }
    }

    private fun respond(exchange: HttpExchange, status: Int, message: String) {
        val html = "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>WatchJobs</title></head>" +
            "<body style=\"font-family:sans-serif;text-align:center;margin-top:20vh\"><h2>WatchJobs</h2><p>$message</p></body></html>"
        val bytes = html.toByteArray(Charsets.UTF_8)
        exchange.responseHeaders.add("Content-Type", "text/html; charset=UTF-8")
        exchange.sendResponseHeaders(status, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }
}
