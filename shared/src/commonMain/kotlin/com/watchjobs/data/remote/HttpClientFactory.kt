package com.watchjobs.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.http.content.OutgoingContent
import io.ktor.serialization.kotlinx.json.json

class HttpResult(val status: Int, val body: String)

// Cada plataforma entrega o motor do Ktor: Android (HttpURLConnection) no Android, OkHttp no Desktop, Js (fetch) na Web.
expect fun createHttpEngine(): HttpClientEngine

expect fun platformBaseUrl(): String

// Modo demonstração: o app usa o FakeBackendTransport (dados em memória) e não precisa do backend.
expect fun platformDemoMode(): Boolean

object AppConfig {
    // URL definida no build (-Pwatchjobs.apiUrl=... ou WATCHJOBS_API_URL) vence a padrão de cada plataforma.
    val baseUrl: String = platformBaseUrl()
}

// Cliente Ktor único do app: JSON pelo ContentNegotiation e os mesmos limites de tempo em todas as plataformas.
fun createHttpClient(engine: HttpClientEngine): HttpClient = HttpClient(engine) {
    expectSuccess = false
    install(ContentNegotiation) { json(ApiJson) }
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        // 90 s: a geração de documentos com IA pode levar perto de um minuto.
        requestTimeoutMillis = 90_000
    }
}

// Motor Ktor (MockEngine) que responde por uma função simples: serve ao modo demonstração e aos testes.
fun scriptedEngine(
    handler: suspend (method: String, url: String, headers: Map<String, String>, body: String?) -> HttpResult
): HttpClientEngine = MockEngine { request ->
    val content = request.body
    val body = (content as? OutgoingContent.ByteArrayContent)?.bytes()?.decodeToString()
    val headers = buildMap {
        request.headers.names().forEach { name -> put(name, request.headers.getAll(name).orEmpty().joinToString(", ")) }
        content.contentType?.let { put(HttpHeaders.ContentType, it.toString()) }
    }
    val result = handler(request.method.value, request.url.toString(), headers, body)
    respond(
        content = result.body,
        status = HttpStatusCode.fromValue(result.status),
        headers = headersOf(HttpHeaders.ContentType, "application/json")
    )
}

// Monta o corpo multipart/form-data com um único arquivo.
fun multipartBody(boundary: String, field: String, fileName: String, contentType: String, bytes: ByteArray): ByteArray {
    val safeName = fileName.replace("\"", "").replace("\r", "").replace("\n", "")
    val head = "--$boundary\r\nContent-Disposition: form-data; name=\"$field\"; filename=\"$safeName\"\r\n" +
        "Content-Type: $contentType\r\n\r\n"
    val tail = "\r\n--$boundary--\r\n"
    return head.encodeToByteArray() + bytes + tail.encodeToByteArray()
}
