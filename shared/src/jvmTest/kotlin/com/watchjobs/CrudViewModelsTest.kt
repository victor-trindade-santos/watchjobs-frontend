package com.watchjobs

import com.watchjobs.data.dto.ApplicationRequest
import com.watchjobs.data.dto.SavedJobRequest
import com.watchjobs.data.repository.ApplicationRepositorio
import com.watchjobs.data.repository.SavedJobRepositorio
import com.watchjobs.model.Application
import com.watchjobs.model.ApplicationStage
import com.watchjobs.model.SavedJob
import com.watchjobs.model.SavedJobStatus
import com.watchjobs.viewmodel.ApplicationViewModel
import com.watchjobs.viewmodel.SavedJobViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ViewModels dos dois CRUDs contra repositórios falsos em memória (sem rede).
class CrudViewModelsTest {
    private class FakeSavedJobs(vararg initial: SavedJob) : SavedJobRepositorio {
        val store = initial.toMutableList()
        val calls = mutableListOf<String>()
        private var nextId = 100L

        override suspend fun list(query: String): List<SavedJob> {
            calls += "list"
            return store.toList()
        }

        override suspend fun get(id: Long): SavedJob = store.first { it.id == id }

        override suspend fun create(request: SavedJobRequest): SavedJob {
            calls += "create:${request.positionRole}"
            return SavedJob(id = nextId++, positionRole = request.positionRole, organizationName = request.organizationName, status = request.status)
                .also { store += it }
        }

        override suspend fun update(id: Long, request: SavedJobRequest): SavedJob {
            calls += "update:$id:${request.positionRole}"
            val updated = SavedJob(id = id, positionRole = request.positionRole, organizationName = request.organizationName, status = request.status)
            store[store.indexOfFirst { it.id == id }] = updated
            return updated
        }

        override suspend fun delete(id: Long) {
            calls += "delete:$id"
            store.removeAll { it.id == id }
        }
    }

    private class FakeApplications(vararg initial: Application) : ApplicationRepositorio {
        val store = initial.toMutableList()
        val calls = mutableListOf<String>()
        private var nextId = 50

        override suspend fun list(query: String): List<Application> {
            calls += "list"
            return store.toList()
        }

        override suspend fun get(id: Int): Application = store.first { it.id == id }

        override suspend fun create(request: ApplicationRequest): Application {
            calls += "create:${request.savedJobId}"
            return Application(id = nextId++, savedJobId = request.savedJobId, stageId = request.stageId, status = request.status, startDate = request.applicationDate)
                .also { store += it }
        }

        override suspend fun update(id: Int, request: ApplicationRequest): Application {
            calls += "update:$id:${request.status}"
            val updated = Application(id = id, savedJobId = request.savedJobId, stageId = request.stageId, status = request.status, startDate = request.applicationDate)
            store[store.indexOfFirst { it.id == id }] = updated
            return updated
        }

        override suspend fun delete(id: Int) {
            calls += "delete:$id"
            store.removeAll { it.id == id }
        }

        override suspend fun stages(): List<ApplicationStage> = listOf(ApplicationStage(1, "Triagem"), ApplicationStage(2, "Entrevista"))
    }

    private suspend fun until(condition: () -> Boolean) = withTimeout(5_000) { while (!condition()) delay(10) }

    private val dev = SavedJob(id = 1, positionRole = "Dev", organizationName = "Acme")
    private val designer = SavedJob(id = 2, positionRole = "Designer", organizationName = "Beta")

    @Test
    fun vagaGravarSemIdFazPostERecarregaALista() = runBlocking {
        val repo = FakeSavedJobs(dev)
        val vm = SavedJobViewModel(repo, FakeApplications())
        until { !vm.loading }

        vm.novo()
        vm.onPositionRole("QA")
        vm.onOrganizationName("Gama")
        var message: String? = null
        vm.gravar { message = it }
        until { message != null }
        until { vm.items.size == 2 }

        assertEquals("create:QA", repo.calls.single { it.startsWith("create") })
        assertEquals("Vaga salva", message)
        assertEquals(listOf("Dev", "QA"), vm.items.map { it.positionRole })
        assertFalse(vm.saving)
    }

    @Test
    fun vagaGravarComIdFazPutERecarregaALista() = runBlocking {
        val repo = FakeSavedJobs(dev)
        val vm = SavedJobViewModel(repo, FakeApplications())
        until { !vm.loading }

        vm.editar(vm.items.single())
        assertEquals("Dev", vm.positionRole)
        assertTrue(vm.isEdit)
        vm.onPositionRole("Dev Sênior")
        var message: String? = null
        vm.gravar { message = it }
        until { message != null }
        until { vm.items.singleOrNull()?.positionRole == "Dev Sênior" }

        assertTrue("update:1:Dev Sênior" in repo.calls)
        assertFalse(repo.calls.any { it.startsWith("create") })
    }

    @Test
    fun vagaApagarFazDeleteERecarregaALista() = runBlocking {
        val repo = FakeSavedJobs(dev, designer)
        val vm = SavedJobViewModel(repo, FakeApplications())
        until { vm.items.size == 2 }

        var message: String? = null
        vm.apagar(1) { message = it }
        until { message != null }
        until { vm.items.size == 1 }

        assertTrue("delete:1" in repo.calls)
        assertEquals("Designer", vm.items.single().positionRole)
        assertEquals("Vaga excluída", message)
    }

    @Test
    fun vagaValidaCamposObrigatoriosSemChamarOBackend() = runBlocking {
        val repo = FakeSavedJobs()
        val vm = SavedJobViewModel(repo, FakeApplications())
        until { !vm.loading }

        vm.novo()
        var message: String? = null
        vm.gravar { message = it }

        assertNull(message)
        assertEquals("Cargo é obrigatório", vm.fieldErrors["positionRole"])
        assertEquals("Empresa é obrigatória", vm.fieldErrors["organizationName"])
        assertFalse(repo.calls.any { it.startsWith("create") || it.startsWith("update") })
    }

    @Test
    fun vagaLimparCamposEsvaziaOFormulario() = runBlocking {
        val vm = SavedJobViewModel(FakeSavedJobs(dev), FakeApplications())
        until { !vm.loading }

        vm.editar(vm.items.single())
        vm.limparCampos()

        assertEquals("", vm.positionRole)
        assertEquals("", vm.organizationName)
        assertNull(vm.status)
        assertTrue(vm.fieldErrors.isEmpty())
    }

    @Test
    fun candidaturaGravarSemIdFazPostERecarregaALista() = runBlocking {
        val apps = FakeApplications()
        val vm = ApplicationViewModel(apps, FakeSavedJobs(dev, designer))
        until { !vm.loading }

        vm.novo(savedJobId = 2)
        until { !vm.formLoading }
        assertEquals("Designer", vm.savedJob?.positionRole)
        vm.onApplicationDate("10/01/2026")
        var message: String? = null
        vm.gravar { message = it }
        until { message != null }
        until { vm.items.size == 1 }

        assertTrue("create:2" in apps.calls)
        assertEquals(LocalDate(2026, 1, 10), vm.items.single().startDate)
    }

    @Test
    fun candidaturaGravarComIdFazPutEApagarFazDelete() = runBlocking {
        val existing = Application(id = 9, savedJobId = 1, stageId = 1, status = "APPLIED", startDate = LocalDate(2026, 1, 5))
        val apps = FakeApplications(existing)
        val vm = ApplicationViewModel(apps, FakeSavedJobs(dev))
        until { vm.items.size == 1 }

        vm.editar(vm.items.single())
        until { !vm.formLoading }
        assertTrue(vm.isEdit)
        vm.onStatus(SavedJobStatus.IN_PROCESS)
        var message: String? = null
        vm.gravar { message = it }
        until { message != null }
        assertTrue("update:9:IN_PROCESS" in apps.calls)

        message = null
        vm.apagar(9) { message = it }
        until { message != null }
        until { vm.items.isEmpty() }
        assertTrue("delete:9" in apps.calls)
    }

    @Test
    fun candidaturaLimparCamposEValidacao() = runBlocking {
        val apps = FakeApplications()
        val vm = ApplicationViewModel(apps, FakeSavedJobs(dev))
        until { !vm.loading }

        vm.novo()
        until { !vm.formLoading }
        vm.limparCampos()
        var message: String? = null
        vm.gravar { message = it }

        assertNull(message)
        assertEquals("Vaga é obrigatória", vm.fieldErrors["savedJobId"])
        assertEquals("Status da candidatura é obrigatório", vm.fieldErrors["status"])
        assertEquals("", vm.applicationDate)
        assertFalse(apps.calls.any { it.startsWith("create") })
    }
}
