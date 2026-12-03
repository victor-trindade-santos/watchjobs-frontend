package com.watchjobs.data.repository

import com.watchjobs.data.dto.SavedJobRequest
import com.watchjobs.data.remote.ApiClient
import com.watchjobs.model.SavedJob

// Contrato do CRUD de vagas salvas; o ViewModel depende dele, o que permite testá-lo com um repositório falso.
interface SavedJobRepositorio {
    suspend fun list(query: String = ""): List<SavedJob>
    suspend fun get(id: Long): SavedJob
    suspend fun create(request: SavedJobRequest): SavedJob
    suspend fun update(id: Long, request: SavedJobRequest): SavedJob
    suspend fun delete(id: Long)
}

// CRUD remoto de vagas salvas: cada método aciona uma rota da API REST pelo cliente Ktor (ApiClient).
class SavedJobRepositorioRemoto(private val api: ApiClient) : SavedJobRepositorio {
    // GET /saved-jobs?q=
    override suspend fun list(query: String): List<SavedJob> = api.get("/saved-jobs" + queryParam(query))

    // GET /saved-jobs/{id}
    override suspend fun get(id: Long): SavedJob = api.get("/saved-jobs/$id")

    // POST /saved-jobs
    override suspend fun create(request: SavedJobRequest): SavedJob = api.post("/saved-jobs", request)

    // PUT /saved-jobs/{id}
    override suspend fun update(id: Long, request: SavedJobRequest): SavedJob = api.put("/saved-jobs/$id", request)

    // DELETE /saved-jobs/{id}
    override suspend fun delete(id: Long) = api.delete("/saved-jobs/$id")
}
