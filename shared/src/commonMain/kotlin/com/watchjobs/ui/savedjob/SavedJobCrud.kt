package com.watchjobs.ui.savedjob

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.watchjobs.navigation.NoTransition
import com.watchjobs.viewmodel.SavedJobViewModel

// Navegação de nível 2 do CRUD de vagas salvas: listagem <-> formulário, com a sua própria pilha.
// O nível 1 (App) decide só qual CRUD está aberto; aqui a pilha começa na lista ou, num atalho vindo de outra
// tela (aviso, quadro, busca), já no formulário daquela vaga.
sealed interface SavedJobPage {
    data object Lista : SavedJobPage
    data class Formulario(val id: Long?) : SavedJobPage
}

@Composable
fun SavedJobCrud(
    viewModel: SavedJobViewModel,
    openFormId: Long?,
    openForm: Boolean,
    reselectCount: Int,
    onApply: (Long) -> Unit,
    onDocuments: ((Long) -> Unit)?,
    showMessage: (String) -> Unit
) {
    val pages = remember {
        mutableStateListOf<SavedJobPage>(SavedJobPage.Lista).also {
            if (openForm) it.add(SavedJobPage.Formulario(openFormId))
        }
    }
    LaunchedEffect(Unit) {
        if (openForm) {
            if (openFormId != null) viewModel.abrirPorId(openFormId) else viewModel.novo()
        }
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
                    SavedJobPage.Lista -> SavedJobListScreen(
                        viewModel = viewModel,
                        onNew = {
                            viewModel.novo()
                            pages.add(SavedJobPage.Formulario(null))
                        },
                        onEdit = { item ->
                            viewModel.editar(item)
                            pages.add(SavedJobPage.Formulario(item.id))
                        },
                        onApply = onApply,
                        showMessage = showMessage
                    )
                    is SavedJobPage.Formulario -> SavedJobFormScreen(
                        viewModel = viewModel,
                        // Gravar já recarregou a lista (carregar() no ViewModel); aqui só volta para ela.
                        onSaved = { message ->
                            back()
                            showMessage(message)
                        },
                        onCancel = back,
                        onDocuments = onDocuments?.let { open -> { page.id?.let(open) } }
                    )
                }
            }
        }
    )
}
