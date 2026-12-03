package com.watchjobs.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.watchjobs.data.dto.SavedJobRequest
import com.watchjobs.data.repository.ApplicationRepositorio
import com.watchjobs.data.repository.SavedJobRepositorio
import com.watchjobs.model.ExperienceLevel
import com.watchjobs.model.JobType
import com.watchjobs.model.SavedJob
import com.watchjobs.model.SavedJobStatus
import com.watchjobs.model.WorkMode
import com.watchjobs.util.parseMoney
import com.watchjobs.util.toInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

// ViewModel do CRUD de vagas salvas: a lista e o formulário compartilham este objeto, e cada ação do
// CRUD é uma função (carregar, gravar, editar, apagar, limparCampos). Cada campo do formulário é um estado.
class SavedJobViewModel(
    private val repositorio: SavedJobRepositorio,
    private val candidaturas: ApplicationRepositorio
) : ViewModel() {
    // Listagem.
    var query by mutableStateOf("")
        private set
    var items by mutableStateOf<List<SavedJob>>(emptyList())
        private set
    var appliedJobIds by mutableStateOf<Set<Long>>(emptySet())
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var pendingDelete by mutableStateOf<SavedJob?>(null)
        private set

    // Formulário: um estado por campo.
    var editingId by mutableStateOf<Long?>(null)
        private set
    var positionRole by mutableStateOf("")
        private set
    var organizationName by mutableStateOf("")
        private set
    var jobUrl by mutableStateOf("")
        private set
    var locationCity by mutableStateOf("")
        private set
    var locationState by mutableStateOf("")
        private set
    var locationCountryCode by mutableStateOf(DEFAULT_COUNTRY)
        private set
    var workMode by mutableStateOf<WorkMode?>(null)
        private set
    var experienceLevel by mutableStateOf<ExperienceLevel?>(null)
        private set
    var jobType by mutableStateOf<JobType?>(null)
        private set
    var salaryMin by mutableStateOf("")
        private set
    var salaryMax by mutableStateOf("")
        private set
    var salaryCurrency by mutableStateOf(DEFAULT_CURRENCY)
        private set
    var status by mutableStateOf<SavedJobStatus?>(SavedJobStatus.SAVED)
        private set
    var notes by mutableStateOf("")
        private set

    // Vaga como veio da API, para mostrar descrição, skills e demais informações (somente leitura).
    var job by mutableStateOf<SavedJob?>(null)
        private set
    var hasApplication by mutableStateOf(false)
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

    fun onPositionRole(value: String) = change("positionRole") { positionRole = value }
    fun onOrganizationName(value: String) = change("organizationName") { organizationName = value }
    fun onJobUrl(value: String) = change("jobUrl") { jobUrl = value }
    fun onLocationCity(value: String) = change("locationCity") { locationCity = value }
    fun onLocationState(value: String) = change("locationState") { locationState = value }
    fun onLocationCountryCode(value: String) = change("locationCountryCode") { locationCountryCode = value.uppercase().take(2) }
    fun onWorkMode(value: WorkMode?) = change("workMode") { workMode = value }
    fun onExperienceLevel(value: ExperienceLevel?) = change("experienceLevel") { experienceLevel = value }
    fun onJobType(value: JobType?) = change("jobType") { jobType = value }
    fun onSalaryMin(value: String) = change("salaryMin") { salaryMin = value }
    fun onSalaryMax(value: String) = change("salaryMax") { salaryMax = value }
    fun onSalaryCurrency(value: String) = change("salaryCurrency") { salaryCurrency = value.uppercase().take(3) }
    fun onStatus(value: SavedJobStatus?) = change("status") { status = value }
    fun onNotes(value: String) = change("notes") { notes = value }

    private fun change(field: String, assign: () -> Unit) {
        assign()
        fieldErrors = fieldErrors - field
    }

    // A busca usa o GET /saved-jobs?q= (consulta com LIKE no backend), com uma pequena espera entre as teclas.
    fun onQueryChange(value: String) {
        query = value
        searchJob?.cancel()
        searchJob = viewModelScope.launchRequest(onError = ::falhaNaLista) {
            delay(300)
            recarregar()
        }
    }

    // GET (lista): carrega as vagas e quais já têm candidatura.
    fun carregar() {
        loading = true
        error = null
        viewModelScope.launchRequest(onError = ::falhaNaLista) { recarregar() }
    }

    private suspend fun recarregar() {
        items = repositorio.list(query)
        appliedJobIds = candidaturas.list().map { it.savedJobId }.toSet()
        loading = false
        error = null
    }

    // POST (sem id) ou PUT (com id); depois recarrega a lista. Só chama onSaved se a gravação der certo.
    fun gravar(onSaved: (String) -> Unit) {
        val salaryMinValue = parseMoney(salaryMin)
        val salaryMaxValue = parseMoney(salaryMax)
        val localErrors = buildMap {
            if (positionRole.isBlank()) put("positionRole", "Cargo é obrigatório")
            if (organizationName.isBlank()) put("organizationName", "Empresa é obrigatória")
            if (status == null) put("status", "Status da vaga é obrigatório")
            if (salaryMin.isNotBlank() && salaryMinValue == null) put("salaryMin", "Valor inválido")
            if (salaryMax.isNotBlank() && salaryMaxValue == null) put("salaryMax", "Valor inválido")
        }
        if (localErrors.isNotEmpty()) {
            fieldErrors = localErrors
            formError = "Confira os campos destacados."
            return
        }
        val request = SavedJobRequest(
            positionRole = positionRole.trim(),
            organizationName = organizationName.trim(),
            jobUrl = jobUrl.blankToNull(),
            locationCity = locationCity.blankToNull(),
            locationState = locationState.blankToNull(),
            locationCountryCode = locationCountryCode.blankToNull()?.uppercase(),
            workMode = workMode,
            experienceLevel = experienceLevel,
            jobType = jobType,
            salaryMin = salaryMinValue,
            salaryMax = salaryMaxValue,
            salaryCurrency = salaryCurrency.blankToNull()?.uppercase(),
            status = status ?: SavedJobStatus.SAVED,
            notes = notes.blankToNull()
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
            onSaved("Vaga salva")
        }
    }

    // Formulário vazio para uma vaga nova (com os valores padrão).
    fun novo() {
        preencher(SavedJob(positionRole = "", organizationName = "", locationCountryCode = DEFAULT_COUNTRY, salaryCurrency = DEFAULT_CURRENCY))
        editingId = null
        job = null
        hasApplication = false
    }

    // Preenche o formulário com a vaga escolhida na lista e busca o conteúdo completo (GET /saved-jobs/{id}).
    fun editar(item: SavedJob) {
        val id = item.id ?: return
        preencher(item)
        editingId = id
        job = item
        hasApplication = id in appliedJobIds
        viewModelScope.launchRequest(onError = { ex -> formError = ex.generalMessage() }) {
            job = repositorio.get(id)
        }
    }

    // Abertura direta pelo id (avisos, quadro, busca de vagas), sem passar pela lista.
    fun abrirPorId(id: Long) {
        editingId = id
        formLoading = true
        formError = null
        viewModelScope.launchRequest(onError = { ex -> formLoading = false; formError = ex.generalMessage() }) {
            val loaded = repositorio.get(id)
            val applied = candidaturas.list().any { it.savedJobId == id }
            preencher(loaded)
            job = loaded
            hasApplication = applied
            formLoading = false
        }
    }

    // DELETE; depois recarrega a lista. A candidatura da vaga é removida junto pelo backend.
    fun apagar(id: Long, onDeleted: (String) -> Unit = {}) {
        pendingDelete = null
        loading = true
        viewModelScope.launchRequest(onError = ::falhaNaLista) {
            repositorio.delete(id)
            carregar()
            onDeleted("Vaga excluída")
        }
    }

    fun pedirExclusao(item: SavedJob) {
        pendingDelete = item
    }

    fun cancelarExclusao() {
        pendingDelete = null
    }

    // Limpar Campos: esvazia todos os campos editáveis e os erros.
    fun limparCampos() {
        positionRole = ""
        organizationName = ""
        jobUrl = ""
        locationCity = ""
        locationState = ""
        locationCountryCode = ""
        workMode = null
        experienceLevel = null
        jobType = null
        salaryMin = ""
        salaryMax = ""
        salaryCurrency = ""
        status = null
        notes = ""
        formError = null
        fieldErrors = emptyMap()
    }

    private fun preencher(source: SavedJob) {
        positionRole = source.positionRole
        organizationName = source.organizationName
        jobUrl = source.jobUrl.orEmpty()
        locationCity = source.locationCity.orEmpty()
        locationState = source.locationState.orEmpty()
        locationCountryCode = source.locationCountryCode.orEmpty()
        workMode = source.workMode
        experienceLevel = source.experienceLevel
        jobType = source.jobType
        salaryMin = source.salaryMin?.toInput().orEmpty()
        salaryMax = source.salaryMax?.toInput().orEmpty()
        salaryCurrency = source.salaryCurrency.orEmpty().trim()
        status = source.status
        notes = source.notes.orEmpty()
        formError = null
        fieldErrors = emptyMap()
        formLoading = false
    }

    private fun falhaNaLista(ex: Throwable) {
        loading = false
        error = ex.generalMessage()
    }

    private companion object {
        const val DEFAULT_COUNTRY = "BR"
        const val DEFAULT_CURRENCY = "BRL"
    }
}

internal fun String.blankToNull(): String? = trim().ifEmpty { null }
