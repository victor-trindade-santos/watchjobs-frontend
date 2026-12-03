package com.watchjobs.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js
import kotlinx.browser.window

actual fun createHttpEngine(): HttpClientEngine = Js.create()

// Padrão: http://localhost:8081. Outro backend pode ser indicado na URL: http://localhost:8080/?api=http://localhost:8082
// A URL de produção vem do build (-Pwatchjobs.apiUrl=... ou WATCHJOBS_API_URL).
actual fun platformBaseUrl(): String =
    queryParam("api")?.ifBlank { null } ?: com.watchjobs.BuildEnv.API_URL.ifEmpty { "http://localhost:8081" }

// Ligado pela URL: http://localhost:8080/?demo
actual fun platformDemoMode(): Boolean = queryParam("demo").let { it != null && it != "false" }

private fun queryParam(name: String): String? =
    window.location.search.removePrefix("?").split("&")
        .firstOrNull { it == name || it.startsWith("$name=") }
        ?.substringAfter("=", "")
