package com.watchjobs.data.repository

import com.watchjobs.data.dto.ApplicationRequest
import com.watchjobs.data.remote.ApiClient
import com.watchjobs.model.Application
import com.watchjobs.model.ApplicationStage

// Contrato do CRUD de candidaturas; o ViewModel depende dele, o que permite testá-lo com um repositório falso.
interface ApplicationRepositorio {
    suspend fun list(query: String = ""): List<Application>
    suspend fun get(id: Int): Application
    suspend fun create(request: ApplicationRequest): Application
    suspend fun update(id: Int, request: ApplicationRequest): Application
    suspend fun delete(id: Int)
    suspend fun stages(): List<ApplicationStage>
}

// CRUD remoto de candidaturas: cada método aciona uma rota da API REST pelo cliente Ktor (ApiClient).
class ApplicationRepositorioRemoto(private val api: ApiClient) : ApplicationRepositorio {
    // GET /applications?q=
    override suspend fun list(query: String): List<Application> = api.get("/applications" + queryParam(query))

    // GET /applications/{id}
    override suspend fun get(id: Int): Application = api.get("/applications/$id")

    // POST /applications
    override suspend fun create(request: ApplicationRequest): Application = api.post("/applications", request)

    // PUT /applications/{id}
    override suspend fun update(id: Int, request: ApplicationRequest): Application = api.put("/applications/$id", request)

    // DELETE /applications/{id}
    override suspend fun delete(id: Int) = api.delete("/applications/$id")

    // GET /application-stages (etapas do processo seletivo, usadas no formulário)
    override suspend fun stages(): List<ApplicationStage> = api.get("/application-stages")
}
