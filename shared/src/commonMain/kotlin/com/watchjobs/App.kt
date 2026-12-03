package com.watchjobs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.watchjobs.data.remote.FakeBackendTransport
import com.watchjobs.data.repository.FeedQuery
import com.watchjobs.data.repository.JobSearchQuery
import com.watchjobs.navigation.NoTransition
import com.watchjobs.ui.application.ApplicationCrud
import com.watchjobs.ui.auth.DeleteAccountDialog
import com.watchjobs.ui.auth.ForgotPasswordScreen
import com.watchjobs.ui.auth.LoginScreen
import com.watchjobs.ui.auth.SignupScreen
import com.watchjobs.ui.components.MainScaffold
import com.watchjobs.ui.components.MainTab
import com.watchjobs.ui.components.UserMenuAction
import com.watchjobs.ui.jobs.JobDetailScreen
import com.watchjobs.ui.jobs.JobSearchScreen
import com.watchjobs.ui.savedjob.SavedJobCrud
import com.watchjobs.ui.theme.WatchJobsColors
import com.watchjobs.ui.theme.WatchJobsTheme
import com.watchjobs.viewmodel.DeleteAccountViewModel
import com.watchjobs.viewmodel.ForgotPasswordViewModel
import com.watchjobs.viewmodel.GoogleSignInViewModel
import com.watchjobs.viewmodel.ApplicationViewModel
import com.watchjobs.viewmodel.JobDetailViewModel
import com.watchjobs.viewmodel.JobSearchViewModel
import com.watchjobs.viewmodel.LoginViewModel
import com.watchjobs.viewmodel.SavedJobViewModel
import com.watchjobs.viewmodel.SignupViewModel
import com.watchjobs.ui.board.BoardScreen
import com.watchjobs.ui.analytics.AnalyticsScreen
import com.watchjobs.viewmodel.AnalyticsViewModel
import com.watchjobs.ui.documents.DocumentsScreen
import com.watchjobs.viewmodel.DocumentsViewModel
import com.watchjobs.ui.feed.DiscoverScreen
import com.watchjobs.ui.feed.FeedScreen
import com.watchjobs.ui.notification.NotificationMenu
import com.watchjobs.ui.notification.NotificationsScreen
import com.watchjobs.model.AppNotification
import com.watchjobs.push.requestPushToken
import com.watchjobs.viewmodel.NotificationCenter
import com.watchjobs.viewmodel.NotificationCenterState
import com.watchjobs.ui.profile.LinkedInImportScreen
import com.watchjobs.ui.profile.AffirmativeProfileScreen
import com.watchjobs.viewmodel.AffirmativeProfileViewModel
import com.watchjobs.ui.profile.PreferencesScreen
import com.watchjobs.ui.profile.ProfileScreen
import com.watchjobs.ui.onboarding.ProvideTour
import com.watchjobs.ui.onboarding.TourOverlay
import com.watchjobs.ui.onboarding.TourRegistry
import com.watchjobs.ui.onboarding.defaultTourSteps
import com.watchjobs.ui.profile.ProfileSetupScreen
import com.watchjobs.viewmodel.ProfileSetupViewModel
import com.watchjobs.viewmodel.BoardViewModel
import com.watchjobs.viewmodel.DiscoverViewModel
import com.watchjobs.viewmodel.FeedViewModel
import com.watchjobs.viewmodel.LinkedInImportViewModel
import com.watchjobs.viewmodel.NotificationsViewModel
import com.watchjobs.viewmodel.PreferencesViewModel
import com.watchjobs.viewmodel.ProfileViewModel
import com.watchjobs.i18n.I18n
import com.watchjobs.i18n.LocalStrings
import com.watchjobs.i18n.ProvideStrings
import com.watchjobs.navigation.Routes
import com.watchjobs.navigation.decideStart
import com.watchjobs.navigation.isLegal
import com.watchjobs.navigation.isPublic
import com.watchjobs.navigation.normalizeRoute
import com.watchjobs.navigation.routeFor
import com.watchjobs.navigation.screenFor
import com.watchjobs.navigation.signedOutScreen
import com.watchjobs.navigation.withMinimumDuration
import com.watchjobs.platform.PlatformKind
import com.watchjobs.ui.landing.LandingScreen
import com.watchjobs.ui.legal.LegalKind
import com.watchjobs.ui.legal.LegalScreen
import com.watchjobs.ui.splash.SplashScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Navegação de nível 1 (entre telas e CRUDs) com Navigation3: a pilha de telas é uma lista observável e o
// NavDisplay mostra a última. O nível 2 (listagem <-> formulário de cada CRUD) fica em SavedJobCrud e ApplicationCrud.
sealed interface Screen {
    // Páginas públicas da web (landing e textos legais).
    data object Landing : Screen
    data object Privacy : Screen
    data object Terms : Screen
    data class Login(val email: String = "") : Screen
    data class ForgotPassword(val email: String = "") : Screen
    data object Signup : Screen
    data object SavedJobs : Screen
    data class SavedJobForm(val id: Long? = null) : Screen
    data object Applications : Screen
    data class ApplicationForm(val id: Int? = null, val savedJobId: Long? = null) : Screen
    data object JobSearch : Screen
    data class JobDetail(val id: Long) : Screen
    data class Discover(val id: Long? = null) : Screen
    data object Notifications : Screen
    data object Profile : Screen
    data class Preferences(val autoFill: Boolean = false) : Screen
    data object AffirmativeProfile : Screen
    data object LinkedInImport : Screen
    data object Board : Screen
    data object Analytics : Screen
    data class Documents(val savedJobId: Long? = null) : Screen
    data object Starting : Screen
    data object ProfileSetup : Screen
}

// Tela inicial após o login: as vagas por match (no modo demonstração, só existe o escopo da prova).
private fun AppContainer.home(): Screen = if (demoMode) Screen.SavedJobs else Screen.JobSearch

// Depois de entrar: o assistente de perfil enquanto o backend não marcar a configuração como concluída.
private suspend fun AppContainer.entryScreen(): Screen {
    if (demoMode) return home()
    val status = runCatching { profileRepository.setupStatus() }.getOrNull()
    return if (status != null && !status.completed) Screen.ProfileSetup else home()
}

@Composable
fun App(container: AppContainer = remember { AppContainer() }) {
    WatchJobsTheme {
        ProvideStrings(onSelectLanguage = container.languagePreference::set) {
            AppRoot(container)
        }
    }
}

@Composable
private fun AppRoot(container: AppContainer) {
    // Toda abertura passa pela tela de carregamento, que decide o destino (app, landing ou login).
    val backStack = remember { mutableStateListOf<Screen>(Screen.Starting) }
    val screen by remember { derivedStateOf { backStack.last() } }
    var reselectCount by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val center = remember { NotificationCenter(container.notificationRepository, scope) }
    val centerState by center.state.collectAsState()
    val tour = remember { TourRegistry() }
    var tourVisible by remember { mutableStateOf(false) }
    var tourChecked by remember { mutableStateOf(false) }
    val navigate: (Screen, String?) -> Unit = { target, message ->
        val top = backStack.last()
        when {
            top == target -> Unit
            // Entre páginas públicas (landing, login, cadastro...) a pilha cresce, e o voltar retorna à anterior.
            top.isPublic() && target.isPublic() -> {
                val existing = backStack.indexOfLast { it::class == target::class }
                if (existing >= 0) {
                    while (backStack.lastIndex > existing) backStack.removeAt(backStack.lastIndex)
                    backStack[existing] = target
                } else {
                    backStack.add(target)
                }
            }
            else -> {
                backStack.add(target)
                backStack.removeRange(0, backStack.size - 1)
            }
        }
        if (message != null) {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    // Um 401 numa rota protegida apaga o token; aqui o app volta para a landing (web) ou o login.
    LaunchedEffect(Unit) {
        container.api.sessionExpired.collect { navigate(signedOutScreen(container.platform), I18n.strings.sessionExpired) }
    }

    // Web: a tela pública aparece no endereço (#/login, #/privacidade...) e o voltar/avançar do navegador funciona.
    val history = container.history
    var previousScreen by remember { mutableStateOf<Screen?>(null) }
    LaunchedEffect(screen) {
        if (history == null || screen == Screen.Starting) return@LaunchedEffect
        val route = routeFor(screen)
        if (normalizeRoute(history.route) != route) {
            val from = previousScreen
            val between = from != null && from != Screen.Starting && from.isPublic() && screen.isPublic()
            if (between) history.push(route) else history.replace(route)
        }
        previousScreen = screen
    }
    DisposableEffect(history) {
        val stop = history?.listen { changed ->
            val route = normalizeRoute(changed)
            if (screen == Screen.Starting || routeFor(screen) == route) return@listen
            val target = screenFor(route)
            when {
                target != null && target.isLegal() -> navigate(target, null)
                container.authRepository.isLoggedIn() ->
                    if (screen.isPublic()) navigate(container.home(), null) else history.replace(Routes.APP)
                else -> navigate(target ?: Screen.Landing, null)
            }
        }
        onDispose { stop?.invoke() }
    }

    // 403 PROFILE_SETUP_REQUIRED em qualquer rota: volta para o assistente de perfil.
    LaunchedEffect(Unit) {
        container.api.profileSetupRequired.collect {
            if (screen != Screen.ProfileSetup) navigate(Screen.ProfileSetup, "Conclua a configuração do perfil para continuar.")
        }
    }

    // Sininho: consulta os avisos não lidos a cada minuto enquanto o usuário está logado.
    val loggedIn = screen != Screen.Starting && !screen.isPublic()
    val refreshUnread: () -> Unit = { center.refresh() }
    LaunchedEffect(loggedIn) {
        if (!loggedIn || container.demoMode) {
            center.clear()
            if (!loggedIn) {
                tourChecked = false
                tourVisible = false
            }
            return@LaunchedEffect
        }
        // Android com Firebase configurado: registra o aparelho para receber push.
        requestPushToken { token ->
            container.pushToken = token
            scope.launch { runCatching { container.notificationRepository.registerDevice(token) } }
        }
        while (true) {
            center.refreshCount()
            delay(60_000)
        }
    }

    // Tour guiado (F06): aparece sozinho uma vez, depois do assistente de perfil, sobre a página inicial.
    val inApp = loggedIn && screen != Screen.Starting && screen != Screen.ProfileSetup
    val startTour: () -> Unit = {
        if (screen != container.home()) navigate(container.home(), null)
        tourVisible = true
    }
    LaunchedEffect(inApp) {
        if (!inApp || container.demoMode || tourChecked) return@LaunchedEffect
        tourChecked = true
        val status = runCatching { container.profileRepository.onboarding() }.getOrNull()
        if (status != null && !status.completed) startTour()
    }

    Box(Modifier.fillMaxSize().background(WatchJobsColors.Background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        ProvideTour(tour) {
            Column(Modifier.fillMaxSize()) {
                if (container.demoMode && screen != Screen.Starting && screen != Screen.Landing) DemoBanner()
                ScreenHost(backStack, onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }) { current ->
                    AppScreen(current, container, navigate, scope, centerState.unread, refreshUnread, center, centerState, startTour, reselectCount) { reselectCount++ }
                }
            }
        }
        if (tourVisible && inApp) {
            TourOverlay(tour, defaultTourSteps) { _ ->
                tourVisible = false
                scope.launch { runCatching { container.profileRepository.completeOnboarding() } }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(20.dp)) { data ->
            Snackbar(data, shape = RectangleShape, containerColor = WatchJobsColors.Ink, contentColor = WatchJobsColors.White)
        }
    }
}

@Composable
private fun AppScreen(
    current: Screen,
    container: AppContainer,
    navigate: (Screen, String?) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope,
    unread: Long,
    refreshUnread: () -> Unit,
    center: NotificationCenter,
    centerState: NotificationCenterState,
    startTour: () -> Unit,
    reselectCount: Int,
    onReselect: () -> Unit
) {
    var showDeleteAccount by remember { mutableStateOf(false) }
    val demo = container.demoMode
    val applicationsHome: Screen = Screen.Board
    // Abre o contexto do aviso: busca concluída, vagas novas, candidatura ou vaga salva.
    val openNotification: (AppNotification) -> Unit = { notification ->
        center.markRead(notification.id)
        val searchId = notification.searchRequestId
        val savedJobId = notification.savedJobId
        val target = when {
            notification.type == "SEARCH_COMPLETED" && searchId != null -> Screen.Discover(searchId)
            notification.type == "SAVED_JOB_ALERT" && savedJobId != null -> Screen.SavedJobForm(savedJobId)
            notification.type == "INTERVIEW_REMINDER" || notification.type == "STALE_APPLICATION" -> Screen.Board
            else -> Screen.JobSearch
        }
        navigate(target, null)
    }
    val logout: () -> Unit = {
        scope.launch {
            container.pushToken?.let { token -> runCatching { container.notificationRepository.unregisterDevice(token) } }
            container.pushToken = null
            container.authRepository.logout()
            container.jobSearchQuery = JobSearchQuery()
            container.feedQuery = FeedQuery()
            navigate(signedOutScreen(container.platform), I18n.strings.signedOut)
        }
    }
    val strings = LocalStrings.current
    // Só a web tem landing: lá, o logo das telas de entrada volta para ela.
    val onHome: (() -> Unit)? = if (container.platform == PlatformKind.WEB) ({ navigate(Screen.Landing, null) }) else null
    val leaveLegal: () -> Unit = {
        navigate(if (container.authRepository.isLoggedIn()) container.home() else signedOutScreen(container.platform), null)
    }
    when (current) {
        Screen.Landing -> LandingScreen(
            onLogin = { navigate(Screen.Login(), null) },
            onSignup = { navigate(Screen.Signup, null) },
            onOpenLegal = { kind -> navigate(if (kind == LegalKind.PRIVACY) Screen.Privacy else Screen.Terms, null) },
            onToggleTheme = { container.themePreference.toggle() }
        )
        Screen.Privacy -> LegalScreen(LegalKind.PRIVACY, onBack = leaveLegal)
        Screen.Terms -> LegalScreen(LegalKind.TERMS, onBack = leaveLegal)
        is Screen.Login -> LoginScreen(
            viewModel = viewModel { LoginViewModel(container.authRepository, current.email) },
            googleViewModel = viewModel { GoogleSignInViewModel(container.authRepository, container.googleSignIn) },
            onLoggedIn = { scope.launch { navigate(container.entryScreen(), null) } },
            onGoogleSuccess = { newUser -> scope.launch { navigate(container.entryScreen(), if (newUser) strings.accountCreatedWelcome else null) } },
            onCreateAccount = { navigate(Screen.Signup, null) },
            onForgotPassword = { navigate(Screen.ForgotPassword(current.email), null) },
            onHome = onHome
        )
        is Screen.ForgotPassword -> ForgotPasswordScreen(
            viewModel = viewModel { ForgotPasswordViewModel(container.authRepository, current.email) },
            onDone = { email -> navigate(Screen.Login(email), strings.passwordWasReset) },
            onBackToLogin = { navigate(Screen.Login(current.email), null) },
            onHome = onHome
        )
        Screen.Signup -> SignupScreen(
            viewModel = viewModel { SignupViewModel(container.authRepository) },
            googleViewModel = viewModel { GoogleSignInViewModel(container.authRepository, container.googleSignIn) },
            onGoogleSuccess = { newUser -> scope.launch { navigate(container.entryScreen(), if (newUser) strings.accountCreatedWelcome else null) } },
            onSignedUp = { email, loggedIn ->
                if (loggedIn) {
                    scope.launch { navigate(container.entryScreen(), strings.accountCreatedWelcome) }
                } else {
                    navigate(Screen.Login(email), strings.accountCreatedLogin)
                }
            },
            onBackToLogin = { navigate(Screen.Login(), null) },
            onHome = onHome
        )
        Screen.Starting -> StartingScreen(container, center, navigate)
        Screen.ProfileSetup -> ProfileSetupScreen(
            viewModel = viewModel { ProfileSetupViewModel(container.profileRepository) },
            profileViewModel = viewModel { ProfileViewModel(container.profileRepository, container.catalogRepository) },
            importViewModel = viewModel { LinkedInImportViewModel(container.profileRepository) },
            preferencesViewModel = viewModel { PreferencesViewModel(container.profileRepository, container.catalogRepository, autoFill = true) },
            onCompleted = { navigate(container.home(), "Perfil configurado. Tudo pronto!") },
            onLogout = logout,
            showMessage = { message -> scope.launch { navigate(Screen.ProfileSetup, message) } }
        )
        else -> MainScaffold(
            initials = container.authRepository.currentUser()?.initials ?: "?",
            currentTab = when (current) {
                is Screen.Applications, is Screen.ApplicationForm, is Screen.Board -> MainTab.APPLICATIONS
                is Screen.JobSearch, is Screen.JobDetail, is Screen.Discover, is Screen.Notifications -> MainTab.JOB_SEARCH
                is Screen.Profile, is Screen.Preferences, is Screen.AffirmativeProfile, is Screen.LinkedInImport, is Screen.Documents -> MainTab.PROFILE
                is Screen.Analytics -> MainTab.ANALYTICS
                else -> MainTab.SAVED_JOBS
            },
            onTabSelected = { tab ->
                val target = when (tab) {
                    MainTab.JOB_SEARCH -> Screen.JobSearch
                    MainTab.SAVED_JOBS -> Screen.SavedJobs
                    MainTab.APPLICATIONS -> applicationsHome
                    MainTab.ANALYTICS -> Screen.Analytics
                    MainTab.PROFILE -> Screen.Profile
                }
                // Tocar na aba que já está aberta volta o CRUD para a listagem (nível 2).
                if (target == current) onReselect() else navigate(target, null)
            },
            tabs = if (demo) listOf(MainTab.JOB_SEARCH, MainTab.SAVED_JOBS, MainTab.APPLICATIONS) else MainTab.entries,
            unreadCount = if (demo) null else unread,
            onToggleTheme = { container.themePreference.toggle() },
            onNotifications = { center.refresh() },
            notifications = { close ->
                NotificationMenu(
                    state = centerState,
                    onOpen = { notification -> close(); openNotification(notification) },
                    onMarkAllRead = center::markAllRead,
                    onSeeMore = { close(); navigate(Screen.Notifications, null) }
                )
            },
            // No modo demonstração não há perfil: a exclusão da conta fica no menu do usuário.
            userMenu = if (demo) listOf(UserMenuAction.DELETE_ACCOUNT, UserMenuAction.LOGOUT) else UserMenuAction.standard,
            onUserMenu = { action ->
                when (action) {
                    UserMenuAction.PROFILE -> navigate(Screen.Profile, null)
                    UserMenuAction.PREFERENCES -> navigate(Screen.Preferences(), null)
                    UserMenuAction.LINKEDIN_IMPORT -> navigate(Screen.LinkedInImport, null)
                    UserMenuAction.DOCUMENTS -> navigate(Screen.Documents(), null)
                    UserMenuAction.TOUR -> startTour()
                    UserMenuAction.DELETE_ACCOUNT -> { showDeleteAccount = true }
                    UserMenuAction.LOGOUT -> logout()
                }
            }
        ) {
            when (current) {
                Screen.SavedJobs, is Screen.SavedJobForm -> {
                    val form = current as? Screen.SavedJobForm
                    SavedJobCrud(
                        viewModel = viewModel { SavedJobViewModel(container.savedJobRepository, container.applicationRepository) },
                        openForm = form != null,
                        openFormId = form?.id,
                        reselectCount = reselectCount,
                        onApply = { id -> navigate(Screen.ApplicationForm(savedJobId = id), null) },
                        onDocuments = if (demo) null else ({ id -> navigate(Screen.Documents(id), null) }),
                        showMessage = { message -> navigate(current, message) }
                    )
                }
                Screen.Applications, is Screen.ApplicationForm -> {
                    val form = current as? Screen.ApplicationForm
                    ApplicationCrud(
                        viewModel = viewModel { ApplicationViewModel(container.applicationRepository, container.savedJobRepository) },
                        openForm = form != null,
                        openFormId = form?.id,
                        preselectedSavedJobId = form?.savedJobId,
                        reselectCount = reselectCount,
                        onOpenSavedJob = { id -> navigate(Screen.SavedJobForm(id), null) },
                        onNewSavedJob = { navigate(Screen.SavedJobForm(), null) },
                        showMessage = { message -> navigate(current, message) }
                    )
                }
                Screen.JobSearch -> if (demo) {
                    JobSearchScreen(
                        viewModel = viewModel {
                            JobSearchViewModel(container.jobSearchRepository, container.jobSearchQuery) { container.jobSearchQuery = it }
                        },
                        onView = { id -> navigate(Screen.JobDetail(id), null) },
                        showMessage = { message -> navigate(Screen.JobSearch, message) }
                    )
                } else {
                    FeedScreen(
                        viewModel = viewModel {
                            FeedViewModel(container.feedRepository, container.jobSearchRepository, container.feedQuery) { container.feedQuery = it }
                        },
                        onView = { id -> navigate(Screen.JobDetail(id), null) },
                        onDiscover = { navigate(Screen.Discover(), null) },
                        onPreferences = { navigate(Screen.Preferences(), null) },
                        showMessage = { message -> navigate(Screen.JobSearch, message) }
                    )
                }
                is Screen.JobDetail -> JobDetailScreen(
                    viewModel = viewModel {
                        JobDetailViewModel(current.id, container.jobSearchRepository, if (demo) null else container.feedRepository)
                    },
                    onBack = { navigate(Screen.JobSearch, null) },
                    onOpenSaved = { savedId -> navigate(savedId?.let { Screen.SavedJobForm(it) } ?: Screen.SavedJobs, null) },
                    showMessage = { message -> navigate(current, message) },
                    onInteracted = { message -> navigate(Screen.JobSearch, message) }
                )
                is Screen.Discover -> DiscoverScreen(
                    viewModel = viewModel { DiscoverViewModel(container.feedRepository, container.profileRepository, current.id) },
                    onView = { id -> navigate(Screen.JobDetail(id), null) },
                    onBack = { navigate(Screen.JobSearch, null) }
                )
                Screen.Notifications -> NotificationsScreen(
                    viewModel = viewModel { NotificationsViewModel(container.notificationRepository) },
                    onOpen = openNotification,
                    onCountChanged = refreshUnread,
                    showMessage = { message -> navigate(Screen.Notifications, message) }
                )
                Screen.Profile -> ProfileScreen(
                    viewModel = viewModel { ProfileViewModel(container.profileRepository, container.catalogRepository) },
                    onPreferences = { navigate(Screen.Preferences(), null) },
                    onAffirmative = { navigate(Screen.AffirmativeProfile, null) },
                    onImport = { navigate(Screen.LinkedInImport, null) },
                    onSearchJobs = { navigate(Screen.JobSearch, null) },
                    onDeleteAccount = { showDeleteAccount = true },
                    showMessage = { message -> navigate(Screen.Profile, message) }
                )
                Screen.AffirmativeProfile -> AffirmativeProfileScreen(
                    viewModel = viewModel { AffirmativeProfileViewModel(container.profileRepository) },
                    onBack = { navigate(Screen.Profile, null) },
                    onOpenPrivacy = { navigate(Screen.Privacy, null) },
                    showMessage = { message -> navigate(Screen.AffirmativeProfile, message) }
                )
                is Screen.Preferences -> PreferencesScreen(
                    viewModel = viewModel { PreferencesViewModel(container.profileRepository, container.catalogRepository, current.autoFill) },
                    onBack = { navigate(Screen.Profile, null) },
                    onSaved = { message -> navigate(Screen.JobSearch, message) },
                    showMessage = { message -> navigate(current, message) }
                )
                Screen.LinkedInImport -> LinkedInImportScreen(
                    viewModel = viewModel { LinkedInImportViewModel(container.profileRepository) },
                    onBack = { navigate(Screen.Profile, null) },
                    onApplied = { message, reviewPreferences ->
                        navigate(if (reviewPreferences) Screen.Preferences(autoFill = true) else Screen.Profile, message)
                    }
                )
                Screen.Board -> BoardScreen(
                    viewModel = viewModel { BoardViewModel(container.boardRepository, container.boardViewPreference) },
                    onOpenSavedJob = { id -> navigate(Screen.SavedJobForm(id), null) },
                    onNewSavedJob = { navigate(Screen.SavedJobForm(), null) },
                    onOpenList = { navigate(Screen.Applications, null) },
                    showMessage = { message -> navigate(Screen.Board, message) }
                )
                Screen.Analytics -> AnalyticsScreen(
                    viewModel = viewModel { AnalyticsViewModel(container.analyticsRepository) },
                    onOpenBoard = { navigate(Screen.Board, null) },
                    onOpenSavedJob = { id -> navigate(Screen.SavedJobForm(id), null) }
                )
                is Screen.Documents -> DocumentsScreen(
                    viewModel = viewModel { DocumentsViewModel(container.documentRepository, container.savedJobRepository, current.savedJobId) },
                    onOpenProfile = { navigate(Screen.Profile, null) },
                    showMessage = { message -> navigate(current, message) }
                )
                else -> Unit
            }
        }
    }
    if (showDeleteAccount) {
        DeleteAccountDialog(
            viewModel = viewModel { DeleteAccountViewModel(container.authRepository) },
            onDeleted = {
                showDeleteAccount = false
                navigate(signedOutScreen(container.platform), I18n.strings.accountDeleted)
            },
            onDismiss = { showDeleteAccount = false }
        )
    }
}

// Abertura: verifica a sessão, carrega o perfil e os dados iniciais (etapas reais da barra de progresso),
// fica pelo menos 600 ms na tela e então decide o destino conforme a plataforma e o endereço.
@Composable
private fun StartingScreen(container: AppContainer, center: NotificationCenter, navigate: (Screen, String?) -> Unit) {
    val strings = LocalStrings.current
    var step by remember { mutableIntStateOf(0) }
    val progress by animateFloatAsState(step / 3f)
    val status = when (step) {
        0 -> strings.splashSession
        1 -> strings.splashProfile
        2 -> strings.splashData
        else -> strings.splashReady
    }
    LaunchedEffect(Unit) {
        val target = withMinimumDuration {
            val loggedIn = container.authRepository.isLoggedIn()
            step = 1
            val appScreen = if (loggedIn) container.entryScreen() else container.home()
            step = 2
            if (loggedIn && !container.demoMode) runCatching { center.loadCount() }
            step = 3
            decideStart(container.authRepository.isLoggedIn(), container.platform, container.history?.route, appScreen)
        }
        navigate(target, null)
    }
    SplashScreen(container.platform, progress, status)
}

// Cada tela da pilha de nível 1 tem o seu ViewModelStore (decorator do Navigation3): os ViewModels vivem
// enquanto a tela está na pilha e são descartados quando ela sai. O dono raiz existe porque o desktop não tem um.
@Composable
private fun ScreenHost(backStack: List<Screen>, onBack: () -> Unit, content: @Composable (Screen) -> Unit) {
    val rootOwner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(rootOwner) {
        onDispose { rootOwner.viewModelStore.clear() }
    }
    CompositionLocalProvider(LocalViewModelStoreOwner provides rootOwner) {
        NavDisplay(
            backStack = backStack,
            onBack = onBack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            transitionSpec = NoTransition,
            popTransitionSpec = NoTransition,
            predictivePopTransitionSpec = { NoTransition() },
            entryProvider = { key -> NavEntry(key) { content(key) } }
        )
    }
}

// Faixa do modo demonstração: deixa claro que os dados são simulados e mostra o acesso pronto.
@Composable
private fun DemoBanner() {
    Box(
        Modifier.fillMaxWidth().background(WatchJobsColors.Red).padding(horizontal = 16.dp, vertical = 6.dp).testTag("demoBanner"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "MODO DEMONSTRAÇÃO · sem backend, dados em memória · entre com ${FakeBackendTransport.DEMO_EMAIL} / ${FakeBackendTransport.DEMO_PASSWORD}",
            style = MaterialTheme.typography.labelMedium,
            color = WatchJobsColors.OnAccent
        )
    }
}
