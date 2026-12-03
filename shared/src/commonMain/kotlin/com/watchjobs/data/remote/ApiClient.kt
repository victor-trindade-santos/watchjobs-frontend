package com.watchjobs.data.remote

import com.watchjobs.data.dto.ApiError
import com.watchjobs.data.dto.AuthResponse
import com.watchjobs.data.dto.RefreshRequest
import com.watchjobs.data.local.TokenStorage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.accept
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val ApiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

class ApiException(val status: Int, val error: ApiError) : Exception(error.message)

// Único ponto de acesso HTTP do app, sobre o HttpClient do Ktor.
// O token Bearer é lido da sessão (TokenStorage) a cada requisição; o erro { code, message, details } vira ApiException.
class ApiClient(
    private val client: HttpClient,
    private val tokenStorage: TokenStorage,
    private val baseUrl: String
) {
    constructor(engine: HttpClientEngine, tokenStorage: TokenStorage, baseUrl: String) :
        this(createHttpClient(engine), tokenStorage, baseUrl)

    @PublishedApi
    internal val json = ApiJson

    private val sessionExpiredFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val refreshMutex = Mutex()

    // Emite quando uma rota protegida responde 401: o token é apagado e o app volta para o login.
    val sessionExpired: SharedFlow<Unit> = sessionExpiredFlow

    // Emite quando o backend exige concluir a configuração do perfil (403 PROFILE_SETUP_REQUIRED).
    private val profileSetupRequiredFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val profileSetupRequired: SharedFlow<Unit> = profileSetupRequiredFlow

    suspend inline fun <reified T> get(path: String): T =
        execute(HttpMethod.Get, path) {}.body()

    suspend inline fun <reified B, reified T> post(path: String, body: B): T =
        execute(HttpMethod.Post, path) { contentType(ContentType.Application.Json); setBody(body) }.body()

    suspend inline fun <reified B, reified T> put(path: String, body: B): T =
        execute(HttpMethod.Put, path) { contentType(ContentType.Application.Json); setBody(body) }.body()

    suspend fun delete(path: String, body: String? = null) {
        request("DELETE", path, body)
    }

    suspend fun request(method: String, path: String, body: String?): String =
        requestWithLatestBody(method, path) { body }

    // O corpo é montado de novo na repetição, porque o refresh pode ter trocado o que ele contém.
    suspend fun requestWithLatestBody(method: String, path: String, buildBody: () -> String?): String =
        execute(HttpMethod.parse(method), path) {
            buildBody()?.let { setBody(TextContent(it, ContentType.Application.Json)) }
        }.bodyAsText()

    // Envio de um arquivo (multipart/form-data), com a mesma renovação de sessão das outras rotas.
    suspend fun upload(path: String, field: String, fileName: String, contentType: String, bytes: ByteArray): String {
        val boundary = "----WatchJobs" + bytes.size + "x" + fileName.hashCode().toUInt()
        val body = multipartBody(boundary, field, fileName, contentType, bytes)
        return execute(HttpMethod.Post, path) {
            setBody(ByteArrayContent(body, ContentType.parse("multipart/form-data; boundary=$boundary")))
        }.bodyAsText()
    }

    // Devolve a resposta 2xx; qualquer outra vira ApiException. Um 401 tenta renovar a sessão uma vez.
    @PublishedApi
    internal suspend fun execute(method: HttpMethod, path: String, configure: HttpRequestBuilder.() -> Unit): HttpResponse {
        val sentToken = tokenStorage.token()
        val response = send(method, path, sentToken, configure)
        if (response.status.isSuccess()) return response
        if (response.status.value == 401 && canRefresh(path)) {
            val refreshed = refreshMutex.withLock {
                val latest = tokenStorage.token()
                if (sentToken != null && latest != null && latest != sentToken) {
                    true
                } else {
                    refreshSession()
                }
            }
            if (refreshed) {
                val retry = send(method, path, tokenStorage.token(), configure)
                if (retry.status.isSuccess()) return retry
                fail(retry, clearSession = retry.status.value == 401)
            }
        }
        fail(response, clearSession = response.status.value == 401 && sentToken != null && !isPublic(path))
    }

    private suspend fun refreshSession(): Boolean {
        val refresh = tokenStorage.refreshToken() ?: return false
        val response = send(HttpMethod.Post, ApiRoutes.REFRESH, null) {
            setBody(TextContent(json.encodeToString(RefreshRequest(refresh)), ContentType.Application.Json))
        }
        if (!response.status.isSuccess()) {
            tokenStorage.clear()
            sessionExpiredFlow.tryEmit(Unit)
            return false
        }
        tokenStorage.save(json.decodeFromString<AuthResponse>(response.bodyAsText()))
        return true
    }

    private fun canRefresh(path: String): Boolean = !isPublic(path) && tokenStorage.refreshToken() != null

    private fun isPublic(path: String): Boolean =
        path == ApiRoutes.LOGIN || path == ApiRoutes.REGISTER || path == ApiRoutes.REFRESH || path == ApiRoutes.GOOGLE ||
            path.startsWith(ApiRoutes.PASSWORD_PREFIX)

    private suspend fun send(method: HttpMethod, path: String, token: String?, configure: HttpRequestBuilder.() -> Unit): HttpResponse =
        try {
            client.request {
                this.method = method
                url(baseUrl + path)
                accept(ContentType.Application.Json)
                if (token != null) bearerAuth(token)
                configure()
            }
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: Exception) {
            throw ApiException(0, ApiError("NETWORK_ERROR", "Não foi possível conectar ao servidor ($baseUrl)."))
        }

    private suspend fun fail(response: HttpResponse, clearSession: Boolean): Nothing {
        val status = response.status.value
        val error = runCatching { json.decodeFromString<ApiError>(response.bodyAsText()) }
            .getOrElse { ApiError("HTTP_$status", "Erro inesperado do servidor ($status).") }
        if (clearSession) {
            tokenStorage.clear()
            sessionExpiredFlow.tryEmit(Unit)
        }
        if (status == 403 && error.code == PROFILE_SETUP_REQUIRED) profileSetupRequiredFlow.tryEmit(Unit)
        throw ApiException(status, error)
    }

    companion object {
        const val PROFILE_SETUP_REQUIRED = "PROFILE_SETUP_REQUIRED"
    }
}
