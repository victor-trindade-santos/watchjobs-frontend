package com.watchjobs.ui.application

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.watchjobs.navigation.NoTransition
import com.watchjobs.viewmodel.ApplicationViewModel

// Navegação de nível 2 do CRUD de candidaturas: listagem <-> formulário, com a sua própria pilha.
// A pilha começa na lista ou, num atalho vindo de outra tela (ex.: "Candidatar-se"), já no formulário.
sealed interface ApplicationPage {
    data object Lista : ApplicationPage
    data class Formulario(val id: Int?) : ApplicationPage
}

@Composable
fun ApplicationCrud(
    viewModel: ApplicationViewModel,
    openForm: Boolean,
    openFormId: Int?,
    preselectedSavedJobId: Long?,
    reselectCount: Int,
    onOpenSavedJob: (Long) -> Unit,
    onNewSavedJob: () -> Unit,
    showMessage: (String) -> Unit
) {
    val pages = remember {
        mutableStateListOf<ApplicationPage>(ApplicationPage.Lista).also {
            if (openForm) it.add(ApplicationPage.Formulario(openFormId))
        }
    }
    LaunchedEffect(Unit) {
        if (openForm) viewModel.abrirFormulario(openFormId, preselectedSavedJobId)
    }
    // Tocar de novo na aba do CRUD volta para a listagem.
    val firstReselect = remember { reselectCount }
    LaunchedEffect(reselectCount) {
        if (reselectCount != firstReselect) while (pages.size > 1) pages.removeAt(pages.lastIndex)
    }
    val back: () -> Unit = { if (pages.size > 1) pages.removeAt(pages.lastIndex) }

    NavDisplay(
        backStack = pages,
        onBack = back,
        transitionSpec = NoTransition,
        popTransitionSpec = NoTransition,
        predictivePopTransitionSpec = { NoTransition() },
        entryProvider = { page ->
            NavEntry(page) {
                when (page) {
                    ApplicationPage.Lista -> ApplicationListScreen(
                        viewModel = viewModel,
                        onNew = {
                            viewModel.novo()
                            pages.add(ApplicationPage.Formulario(null))
                        },
                        onEdit = { item ->
                            viewModel.editar(item)
                            pages.add(ApplicationPage.Formulario(item.id))
                        },
                        onOpenSavedJob = onOpenSavedJob,
                        showMessage = showMessage
                    )
                    is ApplicationPage.Formulario -> ApplicationFormScreen(
                        viewModel = viewModel,
                        // Gravar já recarregou a lista (carregar() no ViewModel); aqui só volta para ela.
                        onSaved = { message ->
                            back()
                            showMessage(message)
                        },
                        onCancel = back,
                        onNewSavedJob = onNewSavedJob
                    )
                }
            }
        }
    )
}
