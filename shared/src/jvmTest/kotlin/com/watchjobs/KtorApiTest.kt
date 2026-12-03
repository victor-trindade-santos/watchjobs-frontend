package com.watchjobs

import com.watchjobs.data.dto.ApplicationRequest
import com.watchjobs.data.dto.AuthResponse
import com.watchjobs.data.dto.SavedJobRequest
import com.watchjobs.data.local.InMemoryKeyValueStore
import com.watchjobs.data.local.TokenStorage
import com.watchjobs.data.remote.ApiClient
import com.watchjobs.data.remote.ApiException
import com.watchjobs.data.remote.ApiJson
import com.watchjobs.data.remote.ApiRoutes
import com.watchjobs.data.remote.HttpResult
import com.watchjobs.data.remote.scriptedEngine
import com.watchjobs.data.repository.ApplicationRepositorioRemoto
import com.watchjobs.data.repository.SavedJobRepositorioRemoto
import com.watchjobs.model.User
import com.watchjobs.model.SavedJobStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ApiClient e repositórios remotos contra um motor Ktor simulado (MockEngine): verbo, caminho, corpo e Bearer.
class KtorApiTest {
    private class Call(val method: String, val url: String, val headers: Map<String, String>, val body: String?)

    private class Env(reply: (Call) -> HttpResult) {
        val calls = mutableListOf<Call>()
        val storage = TokenStorage(InMemoryKeyValueStore(), ApiJson)
        val api = ApiClient(
            scriptedEngine { method, url, headers, body ->
                val call = Call(method, url, headers, body)
                calls += call
                reply(call)
            },
            storage,
            "http://test"
        )
    }

    private val savedJobJson = """{"id":7,"positionRole":"Dev","organizationName":"Acme","status":"SAVED"}"""
    private val applicationJson =
        """{"id":3,"savedJobId":7,"stageId":1,"status":"APPLIED","startDate":"2026-01-10"}"""

    private fun auth(token: String, refresh: String) = AuthResponse(
        token = token,
        expiresAt = LocalDateTime(2030, 1, 1, 0, 0),
        user = User(1, "Ana", "Lima", "ana@watchjobs.com", LocalDate(1995, 1, 1)),
        refreshToken = refresh
    )

    private val savedJobRequest = SavedJobRequest(positionRole = "Dev", organizationName = "Acme", status = SavedJobStatus.SAVED)

    @Test
    fun savedJobRepositorioUsaOVerboECaminhoDeCadaOperacao() = runBlocking {
        val env = Env { call ->
            when (call.method) {
                "DELETE" -> HttpResult(204, "")
                else -> if (call.url.endsWith("/saved-jobs") || call.url.contains("?q=")) {
                    if (call.method == "GET") HttpResult(200, "[$savedJobJson]") else HttpResult(201, savedJobJson)
                } else {
                    HttpResult(200, savedJobJson)
                }
            }
        }
        val repo = SavedJobRepositorioRemoto(env.api)

        assertEquals(1, repo.list().size)
        repo.list("senior dev")
        repo.get(7)
        repo.create(savedJobRequest)
        repo.update(7, savedJobRequest)
        repo.delete(7)

        assertEquals(
            listOf(
                "GET http://test/saved-jobs",
                "GET http://test/saved-jobs?q=senior%20dev",
                "GET http://test/saved-jobs/7",
                "POST http://test/saved-jobs",
                "PUT http://test/saved-jobs/7",
                "DELETE http://test/saved-jobs/7"
            ),
            env.calls.map { "${it.method} ${it.url}" }
        )
        val postBody = env.calls[3].body.orEmpty()
        assertTrue("\"positionRole\":\"Dev\"" in postBody && "\"status\":\"SAVED\"" in postBody, postBody)
        assertTrue(env.calls[4].body.orEmpty().contains("\"organizationName\":\"Acme\""))
        assertNull(env.calls[2].body)
    }

    @Test
    fun applicationRepositorioUsaOVerboECaminhoDeCadaOperacao() = runBlocking {
        val request = ApplicationRequest(savedJobId = 7, stageId = 1, status = "APPLIED", applicationDate = LocalDate(2026, 1, 10))
        val env = Env { call ->
            when {
                call.method == "DELETE" -> HttpResult(204, "")
                call.url.endsWith("/applications") && call.method == "GET" -> HttpResult(200, "[$applicationJson]")
                call.url.endsWith("/application-stages") -> HttpResult(200, """[{"id":1,"name":"Triagem"}]""")
                call.method == "POST" -> HttpResult(201, applicationJson)
                else -> HttpResult(200, applicationJson)
            }
        }
        val repo = ApplicationRepositorioRemoto(env.api)

        assertEquals(3, repo.list().single().id)
        assertEquals("Triagem", repo.stages().single().name)
        repo.get(3)
        repo.create(request)
        repo.update(3, request)
        repo.delete(3)

        assertEquals(
            listOf(
                "GET http://test/applications",
                "GET http://test/application-stages",
                "GET http://test/applications/3",
                "POST http://test/applications",
                "PUT http://test/applications/3",
                "DELETE http://test/applications/3"
            ),
            env.calls.map { "${it.method} ${it.url}" }
        )
        assertTrue("\"applicationDate\":\"2026-01-10\"" in env.calls[3].body.orEmpty())
    }

    @Test
    fun oBearerVemDaSessaoEmCadaRequisicao() = runBlocking {
        val env = Env { HttpResult(200, "[]") }
        SavedJobRepositorioRemoto(env.api).list()
        assertNull(env.calls.last().headers["Authorization"])

        env.storage.save(auth("token-1", "refresh-1"))
        SavedJobRepositorioRemoto(env.api).list()
        assertEquals("Bearer token-1", env.calls.last().headers["Authorization"])

        env.storage.save(auth("token-2", "refresh-2"))
        SavedJobRepositorioRemoto(env.api).list()
        assertEquals("Bearer token-2", env.calls.last().headers["Authorization"])
    }

    @Test
    fun erroDaApiViraApiExceptionComCodigoMensagemEDetalhes() = runBlocking {
        val env = Env {
            HttpResult(400, """{"code":"VALIDATION_ERROR","message":"Dados inválidos","details":{"positionRole":"Cargo é obrigatório"}}""")
        }
        val ex = assertFailsWith<ApiException> { SavedJobRepositorioRemoto(env.api).create(savedJobRequest) }
        assertEquals(400, ex.status)
        assertEquals("VALIDATION_ERROR", ex.error.code)
        assertEquals("Dados inválidos", ex.error.message)
        assertEquals("Cargo é obrigatório", ex.error.details?.get("positionRole"))
    }

    @Test
    fun respostaDeErroSemJsonViraErroGenerico() = runBlocking {
        val env = Env { HttpResult(500, "<html>falha</html>") }
        val ex = assertFailsWith<ApiException> { SavedJobRepositorioRemoto(env.api).list() }
        assertEquals(500, ex.status)
        assertEquals("HTTP_500", ex.error.code)
    }

    @Test
    fun erro401ComRefreshInvalidoLimpaASessaoEAvisa() = runBlocking {
        val env = Env { call ->
            if (call.url.endsWith(ApiRoutes.REFRESH)) {
                HttpResult(401, """{"code":"INVALID_CREDENTIALS","message":"Refresh inválido"}""")
            } else {
                HttpResult(401, """{"code":"UNAUTHORIZED","message":"Não autenticado"}""")
            }
        }
        env.storage.save(auth("token-velho", "refresh-velho"))
        val expired = CompletableDeferred<Unit>()
        val watcher = launch(start = CoroutineStart.UNDISPATCHED) { env.api.sessionExpired.first(); expired.complete(Unit) }

        assertFailsWith<ApiException> { SavedJobRepositorioRemoto(env.api).list() }

        withTimeout(5_000) { expired.await() }
        watcher.cancel()
        assertNull(env.storage.token())
        assertNull(env.storage.refreshToken())
    }

    @Test
    fun erro401RenovaATokenEReenviaARequisicao() = runBlocking {
        val env = Env { call ->
            when {
                call.url.endsWith(ApiRoutes.REFRESH) ->
                    HttpResult(200, ApiJson.encodeToString(AuthResponse.serializer(), auth("token-novo", "refresh-novo")))
                call.headers["Authorization"] != "Bearer token-novo" -> HttpResult(401, """{"code":"UNAUTHORIZED","message":"Não autenticado"}""")
                else -> HttpResult(200, "[]")
            }
        }
        env.storage.save(auth("token-velho", "refresh-velho"))

        assertTrue(SavedJobRepositorioRemoto(env.api).list().isEmpty())
        assertEquals("token-novo", env.storage.token())
    }

    @Test
    fun falhaDeRedeViraApiExceptionDeRede() = runBlocking {
        val api = ApiClient(
            scriptedEngine { _, _, _, _ -> throw IllegalStateException("sem rede") },
            TokenStorage(InMemoryKeyValueStore(), ApiJson),
            "http://test"
        )
        val ex = assertFailsWith<ApiException> { SavedJobRepositorioRemoto(api).list() }
        assertEquals(0, ex.status)
        assertEquals("NETWORK_ERROR", ex.error.code)
    }
}
