package com.watchjobs.ui.application

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.watchjobs.model.SavedJobStatus
import com.watchjobs.ui.components.Breadcrumb
import com.watchjobs.ui.components.ConfirmDialog
import com.watchjobs.ui.components.DropdownField
import com.watchjobs.ui.components.ErrorBanner
import com.watchjobs.ui.components.GhostButton
import com.watchjobs.ui.components.LabeledTextField
import com.watchjobs.ui.components.LoadingBox
import com.watchjobs.ui.components.PageContainer
import com.watchjobs.ui.components.Panel
import com.watchjobs.ui.components.PrimaryButton
import com.watchjobs.ui.components.SecondaryButton
import com.watchjobs.ui.theme.WatchJobsColors
import com.watchjobs.viewmodel.ApplicationViewModel

@Composable
fun ApplicationFormScreen(
    viewModel: ApplicationViewModel,
    onSaved: (String) -> Unit,
    onCancel: () -> Unit,
    onNewSavedJob: () -> Unit
) {
    val errors = viewModel.fieldErrors
    val title = if (viewModel.isEdit) "Editar candidatura" else "Nova candidatura"

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp)) {
        PageContainer {
            Breadcrumb("Candidaturas", title, onCancel)
            Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
            Text(
                "O status escolhido aqui também é gravado na vaga.",
                style = MaterialTheme.typography.bodyMedium,
                color = WatchJobsColors.Muted
            )
            if (viewModel.formLoading) {
                LoadingBox()
                return@PageContainer
            }
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                viewModel.formError?.let { ErrorBanner(it) }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val wide = maxWidth >= 860.dp
                    val main: @Composable (Modifier) -> Unit = { modifier ->
                        Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Panel("Vaga") {
                                DropdownField(
                                    label = "Vaga *",
                                    options = viewModel.availableJobs,
                                    selected = viewModel.savedJob,
                                    optionLabel = { "${it.positionRole} — ${it.organizationName}" },
                                    onSelect = viewModel::onSavedJob,
                                    error = errors["savedJobId"],
                                    allowEmpty = false,
                                    enabled = !viewModel.isEdit,
                                    tag = "appJob"
                                )
                                when {
                                    viewModel.isEdit -> Text("A vaga não muda depois que a candidatura é criada.", style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted)
                                    viewModel.availableJobs.isEmpty() -> {
                                        Text("Todas as suas vagas já têm candidatura. Salve uma vaga nova primeiro.", style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted)
                                        SecondaryButton("+ Nova vaga", onNewSavedJob)
                                    }
                                    else -> Text("Só aparecem as vagas que ainda não têm candidatura.", style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted)
                                }
                            }
                            Panel("Processo") {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    DropdownField("Etapa *", viewModel.stages, viewModel.stage, { it.name }, viewModel::onStage, Modifier.weight(1f), error = errors["stageId"], allowEmpty = false, tag = "appStage")
                                    DropdownField("Status *", SavedJobStatus.applicationStatuses, viewModel.status, { it.label }, viewModel::onStatus, Modifier.weight(1f), error = errors["status"], allowEmpty = false, tag = "appStatus")
                                }
                            }
                            Panel("Datas") {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    LabeledTextField("Início *", viewModel.applicationDate, viewModel::onApplicationDate, Modifier.weight(1f), error = errors["applicationDate"], placeholder = "dd/mm/aaaa", keyboardType = KeyboardType.Number, tag = "appDate")
                                    LabeledTextField("Término", viewModel.endDate, viewModel::onEndDate, Modifier.weight(1f), error = errors["endDate"], placeholder = "dd/mm/aaaa", keyboardType = KeyboardType.Number, tag = "appEndDate")
                                }
                                LabeledTextField("Próxima entrevista", viewModel.interviewAt, viewModel::onInterviewAt, error = errors["interviewAt"], placeholder = "dd/mm/aaaa hh:mm", tag = "appInterview")
                            }
                            Panel("Anotações") {
                                LabeledTextField("Notas", viewModel.notes, viewModel::onNotes, error = errors["notes"], singleLine = false, minLines = 3, tag = "appNotes")
                                LabeledTextField("Feedback", viewModel.feedback, viewModel::onFeedback, error = errors["feedback"], singleLine = false, minLines = 3, tag = "appFeedback")
                            }
                        }
                    }
                    val side: @Composable (Modifier) -> Unit = { modifier ->
                        Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Panel("Resumo") {
                                Text(viewModel.savedJob?.positionRole ?: "Escolha uma vaga", style = MaterialTheme.typography.titleLarge)
                                Text(viewModel.savedJob?.organizationName ?: "", style = MaterialTheme.typography.bodyMedium, color = WatchJobsColors.Muted)
                                Text(
                                    listOfNotNull(viewModel.stage?.name, viewModel.status?.label).joinToString(" · "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WatchJobsColors.Red
                                )
                            }
                            PrimaryButton("Gravar", { viewModel.gravar(onSaved) }, Modifier.fillMaxWidth().testTag("saveButton"), loading = viewModel.saving)
                            SecondaryButton("Limpar Campos", viewModel::limparCampos, Modifier.fillMaxWidth().testTag("clearButton"))
                            if (viewModel.isEdit) {
                                SecondaryButton("Excluir candidatura", viewModel::pedirExclusaoDoFormulario, Modifier.fillMaxWidth().testTag("deleteButton"))
                            }
                            GhostButton("Cancelar", onCancel, Modifier.fillMaxWidth())
                        }
                    }
                    if (wide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            main(Modifier.weight(2f))
                            side(Modifier.weight(1f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            main(Modifier.fillMaxWidth())
                            side(Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }

    if (viewModel.showDeleteConfirm) {
        ConfirmDialog(
            title = "Excluir candidatura?",
            message = "A candidatura será excluída e a vaga voltará para Salva.",
            confirmText = "Excluir",
            onConfirm = { viewModel.editingId?.let { id -> viewModel.apagar(id, onSaved) } },
            onDismiss = viewModel::cancelarExclusao
        )
    }
}
