package com.watchjobs.ui.savedjob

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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.watchjobs.model.ExperienceLevel
import com.watchjobs.model.JobType
import com.watchjobs.model.SavedJob
import com.watchjobs.model.SavedJobStatus
import com.watchjobs.model.WorkMode
import com.watchjobs.ui.jobs.JobDescriptionSections
import com.watchjobs.ui.jobs.JobHeadline
import com.watchjobs.ui.jobs.JobOtherInfo
import com.watchjobs.ui.jobs.JobSkillsSection
import com.watchjobs.util.salaryRange
import com.watchjobs.util.toBr
import com.watchjobs.ui.components.Breadcrumb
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
import com.watchjobs.viewmodel.SavedJobViewModel

@Composable
fun SavedJobFormScreen(
    viewModel: SavedJobViewModel,
    onSaved: (String) -> Unit,
    onCancel: () -> Unit,
    onDocuments: (() -> Unit)? = null
) {
    val errors = viewModel.fieldErrors
    val isEdit = viewModel.isEdit
    val title = if (isEdit) "Editar vaga" else "Nova vaga"
    val uriHandler = LocalUriHandler.current

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp)) {
        PageContainer {
            Breadcrumb("Vagas salvas", title, onCancel)
            Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
            Text(
                if (isEdit) "Atualize os dados e grave." else "Registre uma vaga que chamou sua atenção.",
                style = MaterialTheme.typography.bodyMedium,
                color = WatchJobsColors.Muted
            )
            if (isEdit && onDocuments != null) {
                GhostButton("Gerar currículo adaptado ou cover letter →", onDocuments, Modifier.testTag("openDocuments"), color = WatchJobsColors.Red)
            }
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
                            viewModel.job?.takeIf { it.hasContent }?.let { job -> SavedJobContent(job) }
                            Panel("A vaga") {
                                LabeledTextField("Cargo *", viewModel.positionRole, viewModel::onPositionRole, error = errors["positionRole"], placeholder = "Ex.: Desenvolvedor Kotlin", tag = "jobRole")
                                LabeledTextField("Empresa *", viewModel.organizationName, viewModel::onOrganizationName, error = errors["organizationName"], tag = "jobCompany")
                                LabeledTextField("URL da vaga", viewModel.jobUrl, viewModel::onJobUrl, error = errors["jobUrl"], placeholder = "https://", keyboardType = KeyboardType.Uri, tag = "jobUrl")
                            }
                            Panel("Local") {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    LabeledTextField("Cidade", viewModel.locationCity, viewModel::onLocationCity, Modifier.weight(2f), error = errors["locationCity"], tag = "jobCity")
                                    LabeledTextField("Estado", viewModel.locationState, viewModel::onLocationState, Modifier.weight(1f), error = errors["locationState"], tag = "jobState")
                                    LabeledTextField("País", viewModel.locationCountryCode, viewModel::onLocationCountryCode, Modifier.weight(1f), error = errors["locationCountryCode"], placeholder = "BR", tag = "jobCountry")
                                }
                            }
                            Panel("Detalhes") {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    DropdownField("Modo de trabalho", WorkMode.selectable, viewModel.workMode, { it.label }, viewModel::onWorkMode, Modifier.weight(1f), tag = "jobWorkMode")
                                    DropdownField("Nível", ExperienceLevel.selectable, viewModel.experienceLevel, { it.label }, viewModel::onExperienceLevel, Modifier.weight(1f), tag = "jobLevel")
                                    DropdownField("Contrato", JobType.selectable, viewModel.jobType, { it.label }, viewModel::onJobType, Modifier.weight(1f), tag = "jobType")
                                }
                            }
                            Panel("Salário") {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    LabeledTextField("Mínimo", viewModel.salaryMin, viewModel::onSalaryMin, Modifier.weight(2f), error = errors["salaryMin"], placeholder = "8.000,00", keyboardType = KeyboardType.Decimal, tag = "jobSalaryMin")
                                    LabeledTextField("Máximo", viewModel.salaryMax, viewModel::onSalaryMax, Modifier.weight(2f), error = errors["salaryMax"], placeholder = "12.000,00", keyboardType = KeyboardType.Decimal, tag = "jobSalaryMax")
                                    LabeledTextField("Moeda", viewModel.salaryCurrency, viewModel::onSalaryCurrency, Modifier.weight(1f), error = errors["salaryCurrency"], placeholder = "BRL", tag = "jobCurrency")
                                }
                            }
                            Panel("Notas") {
                                LabeledTextField("Anotações", viewModel.notes, viewModel::onNotes, error = errors["notes"], singleLine = false, minLines = 4, placeholder = "Quem indicou, benefícios, próximos passos…", tag = "jobNotes")
                            }
                        }
                    }
                    val side: @Composable (Modifier) -> Unit = { modifier ->
                        Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Panel("Status") {
                                DropdownField(
                                    label = "Status da vaga *",
                                    options = SavedJobStatus.entries,
                                    selected = viewModel.status,
                                    optionLabel = { it.label },
                                    onSelect = viewModel::onStatus,
                                    error = errors["status"],
                                    allowEmpty = false,
                                    tag = "jobStatus"
                                )
                                if (viewModel.hasApplication) {
                                    Text(
                                        "Esta vaga tem candidatura: o status é copiado para ela. Para voltar a Salva, exclua a candidatura.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WatchJobsColors.Muted
                                    )
                                }
                            }
                            PrimaryButton("Gravar", { viewModel.gravar(onSaved) }, Modifier.fillMaxWidth().testTag("saveButton"), loading = viewModel.saving)
                            viewModel.jobUrl.takeIf { it.startsWith("http://") || it.startsWith("https://") }?.let { url ->
                                SecondaryButton(
                                    "Acessar página original",
                                    { runCatching { uriHandler.openUri(url) } },
                                    Modifier.fillMaxWidth().testTag("openJob")
                                )
                            }
                            SecondaryButton("Limpar Campos", viewModel::limparCampos, Modifier.fillMaxWidth().testTag("clearButton"))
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
}

// Só as vagas salvas pela busca trazem descrição, skills e fonte; as cadastradas à mão não mostram este bloco.
private val SavedJob.hasContent: Boolean
    get() = !fullDescription.isNullOrBlank() || skills.isNotEmpty() || sourceName != null

// Conteúdo da vaga como veio da API (somente leitura), no mesmo formato da tela Detalhes da vaga.
@Composable
private fun SavedJobContent(job: SavedJob) {
    Panel("Detalhes da vaga", Modifier.testTag("savedJobContent")) {
        JobHeadline(
            company = job.organizationName,
            title = job.positionRole,
            meta = listOfNotNull(
                listOfNotNull(job.locationCity, job.locationState).joinToString(", ").ifEmpty { job.rawLocation },
                salaryRange(job.salaryMin, job.salaryMax, job.salaryCurrency),
                job.workMode?.takeIf { it != WorkMode.UNKNOWN }?.label
            )
        )
        JobDescriptionSections(job.fullDescription)
        JobSkillsSection(job.skills)
        JobOtherInfo(
            listOf(
                "Fonte" to job.sourceName,
                "Área" to job.roleFamily,
                "Local informado" to job.rawLocation,
                "Nível" to job.experienceLevel?.takeIf { it != ExperienceLevel.UNKNOWN }?.label,
                "Contrato" to job.jobType?.takeIf { it != JobType.UNKNOWN }?.label,
                "Salva em" to job.savedAt?.toBr()
            )
        )
    }
}
