package com.watchjobs.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.watchjobs.data.repository.ProfileRepository
import com.watchjobs.model.AffirmativeConsent
import com.watchjobs.model.AffirmativeGroup
import com.watchjobs.model.AffirmativeProfile
import com.watchjobs.model.AffirmativeProfileRequest
import com.watchjobs.model.ConsentEvent
import com.watchjobs.util.toBr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

// Dado sensível (LGPD): o toString nunca mostra os grupos.
data class AffirmativeForm(
    val consent: Boolean = false,
    val preferNotToSay: Boolean = false,
    val groups: Set<AffirmativeGroup> = emptySet()
) {
    override fun toString() = "AffirmativeForm(***)"
}

data class AffirmativeState(
    val form: AffirmativeForm = AffirmativeForm(),
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: AffirmativeProfile? = null,
    val consents: List<ConsentEvent> = emptyList()
) {
    override fun toString() = "AffirmativeState(***)"
}

// "Consentimento dado em 10/12/2026 14:03 (texto afirmativo-2026-12)": só datas e versão, nunca os grupos.
fun consentEventLabel(event: ConsentEvent): String {
    val whenText = runCatching { Instant.parse(event.occurredAt).toLocalDateTime(TimeZone.currentSystemDefault()).toBr() }.getOrDefault(event.occurredAt)
    val action = if (event.action == "REVOKED") "retirado" else "dado"
    return "Consentimento $action em $whenText (texto ${event.consentTextVersion})"
}

// Grupos afirmativos (F3): só em memória, sem armazenamento local. Sem consentimento nada é enviado.
class AffirmativeProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(AffirmativeState())
    val state: StateFlow<AffirmativeState> = mutableState.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launchRequest(onError = { ex -> mutableState.update { it.copy(loading = false, error = ex.generalMessage()) } }) {
            val saved = repository.affirmative()
            val consents = runCatching { repository.affirmativeConsents() }.getOrDefault(emptyList())
            mutableState.update {
                it.copy(
                    form = saved?.toForm() ?: AffirmativeForm(),
                    saved = saved,
                    consents = consents,
                    loading = false,
                    error = null
                )
            }
        }
    }

    private fun AffirmativeProfile.toForm() = AffirmativeForm(
        consent = true,
        preferNotToSay = preferNotToSay,
        groups = groups.mapNotNull { name -> AffirmativeGroup.entries.firstOrNull { it.name == name } }.toSet()
    )

    fun setConsent(value: Boolean) = mutableState.update { it.copy(form = it.form.copy(consent = value), error = null) }

    fun toggleGroup(group: AffirmativeGroup) = mutableState.update {
        val groups = if (group in it.form.groups) it.form.groups - group else it.form.groups + group
        it.copy(form = it.form.copy(groups = groups, preferNotToSay = false))
    }

    fun setPreferNotToSay(value: Boolean) = mutableState.update {
        it.copy(form = it.form.copy(preferNotToSay = value, groups = if (value) emptySet() else it.form.groups))
    }

    fun save(onSaved: (String) -> Unit) {
        val form = state.value.form
        if (!form.consent) {
            mutableState.update { it.copy(error = "Marque o consentimento para salvar. Para retirar o consentimento, use \"Apagar tudo e retirar consentimento\".") }
            return
        }
        mutableState.update { it.copy(saving = true, error = null) }
        viewModelScope.launchRequest(onError = { ex -> mutableState.update { it.copy(saving = false, error = ex.generalMessage()) } }) {
            val saved = repository.saveAffirmative(
                AffirmativeProfileRequest(
                    consent = true,
                    consentTextVersion = AffirmativeConsent.VERSION,
                    preferNotToSay = form.preferNotToSay,
                    groups = form.groups.map { it.name }
                )
            )
            val consents = runCatching { repository.affirmativeConsents() }.getOrDefault(state.value.consents)
            mutableState.update { it.copy(saving = false, saved = saved, consents = consents) }
            onSaved("Informações salvas.")
        }
    }

    fun deleteAll(onDeleted: (String) -> Unit) {
        mutableState.update { it.copy(saving = true, error = null) }
        viewModelScope.launchRequest(onError = { ex -> mutableState.update { it.copy(saving = false, error = ex.generalMessage()) } }) {
            repository.deleteAffirmative()
            val consents = runCatching { repository.affirmativeConsents() }.getOrDefault(state.value.consents)
            mutableState.update { it.copy(saving = false, form = AffirmativeForm(), saved = null, consents = consents) }
            onDeleted("Dados apagados e consentimento retirado.")
        }
    }
}
