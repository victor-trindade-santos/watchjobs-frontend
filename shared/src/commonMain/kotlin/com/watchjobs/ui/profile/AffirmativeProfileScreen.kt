package com.watchjobs.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.watchjobs.model.AffirmativeGroup
import com.watchjobs.ui.components.Breadcrumb
import com.watchjobs.ui.components.ConfirmDialog
import com.watchjobs.ui.components.ErrorBanner
import com.watchjobs.ui.components.GhostButton
import com.watchjobs.ui.components.Hairline
import com.watchjobs.ui.components.LoadingBox
import com.watchjobs.ui.components.PageContainer
import com.watchjobs.ui.components.Panel
import com.watchjobs.ui.components.PrimaryButton
import com.watchjobs.ui.components.SecondaryButton
import com.watchjobs.ui.theme.WatchJobsColors
import com.watchjobs.viewmodel.AffirmativeProfileViewModel
import com.watchjobs.viewmodel.consentEventLabel

// Grupos afirmativos (opcional): dado sensível, só com consentimento específico, apagável a qualquer momento.
@Composable
fun AffirmativeProfileScreen(
    viewModel: AffirmativeProfileViewModel,
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
    showMessage: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val form = state.form
    var confirmDelete by remember { mutableStateOf(false) }
    var historyOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp)) {
        PageContainer(maxWidth = 900.dp) {
            Breadcrumb("Perfil", "Grupos afirmativos (opcional)", onBack)
            Hairline(Modifier.padding(top = 8.dp, bottom = 16.dp))
            if (state.loading) {
                LoadingBox()
                return@PageContainer
            }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    Modifier.fillMaxWidth().background(WatchJobsColors.RedSoft).border(1.dp, WatchJobsColors.Red).padding(16.dp).testTag("affirmativeNotice"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Dado sensível (LGPD)", style = MaterialTheme.typography.titleMedium, color = WatchJobsColors.RedDark)
                    Text(
                        "Informar é opcional. Usaremos estas informações somente para mostrar vagas afirmativas (exclusivas ou preferenciais) para você. " +
                            "Não aparecem no seu perfil, não são compartilhadas e você pode apagá-las quando quiser. " +
                            "Quem não informa é tratado como fora dos grupos.",
                        style = MaterialTheme.typography.bodyMedium, color = WatchJobsColors.Ink
                    )
                }
                state.error?.let { ErrorBanner(it) }
                CheckRow(
                    "Concordo que o WatchJobs trate estes dados sensíveis para filtrar vagas afirmativas para mim.",
                    form.consent, true, "affirmativeConsent", viewModel::setConsent
                )
                Panel("Grupos") {
                    AffirmativeGroup.entries.forEach { group ->
                        CheckRow(group.label, group in form.groups, form.consent, "group_${group.name}") { viewModel.toggleGroup(group) }
                    }
                    CheckRow("Prefiro não dizer", form.preferNotToSay, form.consent, "preferNotToSay", viewModel::setPreferNotToSay)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("Salvar", { viewModel.save(showMessage) }, loading = state.saving, modifier = Modifier.testTag("saveAffirmative"))
                    if (state.saved != null) {
                        SecondaryButton("Apagar tudo e retirar consentimento", { confirmDelete = true }, Modifier.testTag("deleteAffirmative"))
                    }
                }
                Panel("Histórico do consentimento") {
                    GhostButton(if (historyOpen) "Ocultar" else "Mostrar (${state.consents.size})", { historyOpen = !historyOpen }, Modifier.testTag("toggleConsentHistory"))
                    if (historyOpen) {
                        Column(Modifier.testTag("consentHistory"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (state.consents.isEmpty()) Text("Nenhum registro.", style = MaterialTheme.typography.bodyMedium, color = WatchJobsColors.Muted)
                            state.consents.forEach { Text(consentEventLabel(it), style = MaterialTheme.typography.bodyMedium) }
                        }
                    }
                    Text(
                        "Guardamos só estas datas, sem os grupos, para comprovar o seu consentimento. O histórico é apagado quando você exclui a conta.",
                        style = MaterialTheme.typography.bodySmall, color = WatchJobsColors.Muted
                    )
                }
                GhostButton("Ver Política de Privacidade", onOpenPrivacy, Modifier.testTag("openPrivacy"))
            }
        }
    }
    if (confirmDelete) {
        ConfirmDialog(
            "Apagar tudo?",
            "Os grupos informados serão apagados e o consentimento retirado. Você pode informar de novo quando quiser.",
            "Apagar tudo",
            onConfirm = { confirmDelete = false; viewModel.deleteAll(showMessage) },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, enabled: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(enabled = enabled) { onChange(!checked) }.testTag(tag), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked,
            onCheckedChange = if (enabled) onChange else null,
            enabled = enabled,
            colors = CheckboxDefaults.colors(checkedColor = WatchJobsColors.Red)
        )
        Text(label, style = MaterialTheme.typography.bodyMedium, color = if (enabled) WatchJobsColors.Ink else WatchJobsColors.Muted)
    }
}
