package com.watchjobs

import com.watchjobs.data.local.BoardViewPreference
import com.watchjobs.data.local.InMemoryKeyValueStore
import com.watchjobs.data.local.KeyValueStore
import com.watchjobs.data.local.ThemePreference
import com.watchjobs.data.local.TokenStorage
import com.watchjobs.data.local.createKeyValueStore
import com.watchjobs.data.remote.ApiClient
import com.watchjobs.data.remote.ApiJson
import io.ktor.client.engine.HttpClientEngine
import com.watchjobs.data.remote.AppConfig
import com.watchjobs.data.remote.FakeBackendTransport
import com.watchjobs.data.remote.createHttpEngine
import com.watchjobs.data.remote.platformDemoMode
import com.watchjobs.data.repository.AnalyticsRepository
import com.watchjobs.data.repository.ApplicationRepositorioRemoto
import com.watchjobs.data.repository.AuthRepository
import com.watchjobs.data.repository.BoardRepository
import com.watchjobs.data.repository.CatalogRepository
import com.watchjobs.data.repository.DocumentRepository
import com.watchjobs.data.repository.FeedQuery
import com.watchjobs.data.repository.FeedRepository
import com.watchjobs.data.repository.JobSearchQuery
import com.watchjobs.data.repository.JobSearchRepository
import com.watchjobs.data.repository.NotificationRepository
import com.watchjobs.data.repository.ProfileRepository
import com.watchjobs.data.repository.SavedJobRepositorioRemoto
import com.watchjobs.i18n.LanguagePreference
import com.watchjobs.platform.BrowserHistory
import com.watchjobs.platform.PlatformKind
import com.watchjobs.platform.createBrowserHistory
import com.watchjobs.platform.currentPlatform
import com.watchjobs.platform.google.DemoGoogleSignIn
import com.watchjobs.platform.google.GoogleSignIn
import com.watchjobs.platform.google.platformGoogleSignIn

// Injeção de dependências manual: cria uma vez o cliente HTTP, o armazenamento e os repositórios.
// No modo demonstração, o HTTP é trocado pelo backend simulado em memória e o token fica só na memória.
class AppContainer(
    val demoMode: Boolean = platformDemoMode(),
    engine: HttpClientEngine = if (demoMode) FakeBackendTransport().engine() else createHttpEngine(),
    store: KeyValueStore = if (demoMode) InMemoryKeyValueStore() else createKeyValueStore(),
    baseUrl: String = if (demoMode) "demo://watchjobs" else AppConfig.baseUrl,
    // Plataforma (decide se há landing) e o histórico do navegador (rotas por hash; só existe na web).
    val platform: PlatformKind = currentPlatform,
    val history: BrowserHistory? = createBrowserHistory(),
    // Login com Google: no modo demonstração não abre nada externo.
    val googleSignIn: GoogleSignIn = if (demoMode) DemoGoogleSignIn() else platformGoogleSignIn()
) {
    val tokenStorage = TokenStorage(store, ApiJson)
    val api = ApiClient(engine, tokenStorage, baseUrl)
    val authRepository = AuthRepository(api, tokenStorage)
    val savedJobRepository = SavedJobRepositorioRemoto(api)
    val applicationRepository = ApplicationRepositorioRemoto(api)
    val jobSearchRepository = JobSearchRepository(api)
    val profileRepository = ProfileRepository(api)
    val catalogRepository = CatalogRepository(api)
    val feedRepository = FeedRepository(api)
    val notificationRepository = NotificationRepository(api)
    val boardRepository = BoardRepository(api)
    val boardViewPreference = BoardViewPreference(store)
    val themePreference = ThemePreference(store).also { it.applySaved() }
    val languagePreference = LanguagePreference(store).also { it.applySaved() }
    val analyticsRepository = AnalyticsRepository(api)
    val documentRepository = DocumentRepository(api)

    // Última busca em "Buscar vagas", para voltar dos Detalhes da vaga com os mesmos filtros.
    var jobSearchQuery = JobSearchQuery()

    // Filtros da página de vagas: continuam os mesmos ao abrir uma vaga e voltar.
    var feedQuery = FeedQuery()

    // Token FCM do aparelho (Android), para descadastrar ao sair da conta.
    var pushToken: String? = null
}
