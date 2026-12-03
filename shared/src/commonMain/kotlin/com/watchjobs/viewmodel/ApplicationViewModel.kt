package com.watchjobs.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.watchjobs.data.dto.ApplicationRequest
import com.watchjobs.data.repository.ApplicationRepositorio
import com.watchjobs.data.repository.SavedJobRepositorio
import com.watchjobs.model.Application
import com.watchjobs.model.ApplicationStage
import com.watchjobs.model.SavedJob
import com.watchjobs.model.SavedJobStatus
import com.watchjobs.util.parseBrDate
import com.watchjobs.util.parseBrDateTime
import com.watchjobs.util.toBr
import com.watchjobs.util.today
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

// ViewModel do CRUD de candidaturas: a lista (quadro) e o formulário compartilham este objeto, e cada ação
// do CRUD é uma função (carregar, gravar, editar, apagar, limparCampos). Cada campo do formulário é um estado.
class ApplicationViewModel(
    private val repositorio: ApplicationRepositorio,
    private val vagas: SavedJobRepositorio
) : ViewModel() {
    // Listagem.
    var query by mutableStateOf("")
        private set
    var items by mutableStateOf<List<Application>>(emptyList())
        private set

    // Vagas salvas que ainda não têm candidatura (coluna "Vagas salvas" do quadro).
    var savedJobs by mutableStateOf<List<SavedJob>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var pendingDelete by mutableStateOf<Application?>(null)
        private set
    var showDeleteConfirm by mutableStateOf(false)
        private set

    // Formulário: um estado por campo.
    var editingId by mutableStateOf<Int?>(null)
        private set
    var savedJob by mutableStateOf<SavedJob?>(null)
        private set
    var stage by mutableStateOf<ApplicationStage?>(null)
        private set
    var status by mutableStateOf<SavedJobStatus?>(SavedJobStatus.APPLIED)
        private set
    var applicationDate by mutableStateOf("")
        private set
    var endDate by mutableStateOf("")
        private set
    var interviewAt by mutableStateOf("")
        private set
    var notes by mutableStateOf("")
        private set
    var feedback by mutableStateOf("")
        private set

    var availableJobs by mutableStateOf<List<SavedJob>>(emptyList())
        private set
    var stages by mutableStateOf<List<ApplicationStage>>(emptyList())
        private set
    var formLoading by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set
    var formError by mutableStateOf<String?>(null)
        private set
    var fieldErrors by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    val isEdit: Boolean get() = editingId != null

    private var searchJob: Job? = null

    init {
        carregar()
    }

    fun onSavedJob(value: SavedJob?) = change("savedJobId") { savedJob = value }
    fun onStage(value: ApplicationStage?) = change("stageId") { stage = value }
    fun onStatus(value: SavedJobStatus?) = change("status") { status = value }
    fun onApplicationDate(value: String) = change("applicationDate") { applicationDate = value }
    fun onEndDate(value: String) = change("endDate") { endDate = value }
    fun onInterviewAt(value: String) = change("interviewAt") { interviewAt = value }
    fun onNotes(value: String) = change("notes") { notes = value }
    fun onFeedback(value: String) = change("feedback") { feedback = value }

    private fun change(field: String, assign: () -> Unit) {
        assign()
        fieldErrors = fieldErrors - field
    }

    // GET /applications?q= faz o LIKE em notas, feedback, cargo e empresa da vaga.
    fun onQueryChange(value: String) {
        query = value
        searchJob?.cancel()
        searchJob = viewModelScope.launchRequest(onError = ::falhaNaLista) {
            delay(300)
            recarregar()
        }
    }

    // GET (lista): carrega as candidaturas e as vagas salvas sem candidatura.
    fun carregar() {
        loading = true
        error = null
        viewModelScope.launchRequest(onError = ::falhaNaLista) { recarregar() }
    }

    private suspend fun recarregar() {
        items = repositorio.list(query)
        // SAVED e PLANNING_TO_APPLY são justamente os status de vaga sem candidatura.
        savedJobs = vagas.list(query).filter { it.status in SAVED_ONLY_STATUSES }
        loading = false
        error = null
    }

    // POST (sem id) ou PUT (com id); depois recarrega a lista. Só chama onSaved se a gravação der certo.
    fun gravar(onSaved: (String) -> Unit) {
        val startDate = parseBrDate(applicationDate)
        val finish = parseBrDate(endDate)
        val interview = parseBrDateTime(interviewAt)
        val localErrors = buildMap {
            if (savedJob == null) put("savedJobId", "Vaga é obrigatória")
            if (stage == null) put("stageId", "Etapa da candidatura é obrigatória")
            if (status == null) put("status", "Status da candidatura é obrigatório")
            if (startDate == null) {
                put("applicationDate", if (applicationDate.isBlank()) "Data da candidatura é obrigatória" else "Data inválida (use dd/mm/aaaa)")
            }
            if (endDate.isNotBlank() && finish == null) put("endDate", "Data inválida (use dd/mm/aaaa)")
            if (interviewAt.isNotBlank() && interview == null) put("interviewAt", "Use dd/mm/aaaa hh:mm")
        }
        val job = savedJob
        val selectedStage = stage
        val selectedStatus = status
        if (localErrors.isNotEmpty() || startDate == null || job == null || selectedStage == null || selectedStatus == null) {
            fieldErrors = localErrors
            formError = "Confira os campos destacados."
            return
        }
        val request = ApplicationRequest(
            savedJobId = job.id ?: return,
            stageId = selectedStage.id,
            status = selectedStatus.name,
            applicationDate = startDate,
            endDate = finish,
            interviewAt = interview,
            notes = notes.blankToNull(),
            feedback = feedback.blankToNull()
        )
        saving = true
        formError = null
        fieldErrors = emptyMap()
        val id = editingId
        viewModelScope.launchRequest(
            onError = { ex ->
                saving = false
                formError = ex.generalMessage()
                fieldErrors = ex.fieldErrors()
            }
        ) {
            if (id == null) repositorio.create(request) else repositorio.update(id, request)
            saving = false
            carregar()
            onSaved("Candidatura salva. O status da vaga foi atualizado.")
        }
    }

    // Formulário para uma candidatura nova; savedJobId pré-seleciona a vaga (ex.: "Candidatar-se" na lista de vagas).
    fun novo(savedJobId: Long? = null) = abrirFormulario(null, savedJobId)

    // Edição: busca a candidatura (GET /applications/{id}) e preenche o formulário.
    fun editar(item: Application) {
        item.id?.let { abrirFormulario(it, null) }
    }

    fun abrirFormulario(id: Int?, savedJobId: Long?) {
        editingId = id
        formLoading = true
        formError = null
        fieldErrors = emptyMap()
        viewModelScope.launchRequest(onError = { ex -> formLoading = false; formError = ex.generalMessage() }) {
            val loadedStages = repositorio.stages()
            val jobs = vagas.list()
            val applications = repositorio.list()
            stages = loadedStages
            if (id != null) {
                val application = repositorio.get(id)
                val job = jobs.firstOrNull { it.id == application.savedJobId }
                    ?: SavedJob(id = application.savedJobId, positionRole = application.positionRole, organizationName = application.organizationName)
                availableJobs = listOf(job)
                preencher(application, job, loadedStages)
            } else {
                // Na criação, só as vagas que ainda não têm candidatura (uma candidatura por vaga).
                val applied = applications.map { it.savedJobId }.toSet()
                val available = jobs.filter { it.id !in applied }
                availableJobs = available
                savedJob = available.firstOrNull { it.id == savedJobId }
                stage = loadedStages.firstOrNull()
                status = SavedJobStatus.APPLIED
                applicationDate = today().toBr()
                endDate = ""
                interviewAt = ""
                notes = ""
                feedback = ""
            }
            formLoading = false
        }
    }

    // DELETE; depois recarrega a lista. A vaga volta para Salva (regra do backend).
    fun apagar(id: Int, onDeleted: (String) -> Unit = {}) {
        pendingDelete = null
        showDeleteConfirm = false
        loading = true
        viewModelScope.launchRequest(onError = ::falhaNaLista) {
            repositorio.delete(id)
            carregar()
            onDeleted("Candidatura excluída. A vaga voltou para Salva.")
        }
    }

    fun pedirExclusao(item: Application) {
        pendingDelete = item
    }

    fun pedirExclusaoDoFormulario() {
        showDeleteConfirm = true
    }

    fun cancelarExclusao() {
        pendingDelete = null
        showDeleteConfirm = false
    }

    // Limpar Campos: na edição, a vaga continua travada.
    fun limparCampos() {
        if (!isEdit) savedJob = null
        stage = null
        status = null
        applicationDate = ""
        endDate = ""
        interviewAt = ""
        notes = ""
        feedback = ""
        formError = null
        fieldErrors = emptyMap()
    }

    private fun preencher(application: Application, job: SavedJob, loadedStages: List<ApplicationStage>) {
        savedJob = job
        stage = loadedStages.firstOrNull { it.id == application.stageId } ?: ApplicationStage(application.stageId, application.stageName)
        status = SavedJobStatus.entries.firstOrNull { it.name == application.status }
        applicationDate = application.startDate.toBr()
        endDate = application.endDate?.toBr().orEmpty()
        interviewAt = application.interviewAt?.toBr().orEmpty()
        notes = application.notes.orEmpty()
        feedback = application.feedback.orEmpty()
    }

    private fun falhaNaLista(ex: Throwable) {
        loading = false
        error = ex.generalMessage()
    }

    private companion object {
        val SAVED_ONLY_STATUSES = setOf(SavedJobStatus.SAVED, SavedJobStatus.PLANNING_TO_APPLY)
    }
}
