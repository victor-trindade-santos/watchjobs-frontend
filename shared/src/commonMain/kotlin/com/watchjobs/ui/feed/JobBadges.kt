package com.watchjobs.ui.feed

import com.watchjobs.model.FeedItem
import com.watchjobs.model.JobPosting
import com.watchjobs.model.MatchResult

data class JobBadge(val key: String, val text: String)

// Selos da vaga, em ordem fixa. Só mostram dados da vaga, nunca os grupos do usuário.
object JobBadges {
    private val groupLabels = mapOf(
        "PCD" to "PcD",
        "BLACK" to "pessoas negras",
        "INDIGENOUS" to "pessoas indígenas",
        "WOMAN" to "mulheres",
        "TRANS" to "pessoas trans",
        "LGBTQIA" to "LGBTQIA+",
        "AGE_50_PLUS" to "50+"
    )

    fun of(item: FeedItem): List<JobBadge> =
        build(item.job, item.tier, item.flex, item.languageMismatch, item.job.seniorityAmbiguous)

    fun of(job: JobPosting, match: MatchResult?): List<JobBadge> =
        build(job, match?.tier ?: "FULL", match?.flex, match?.languageMismatch ?: false, job.seniorityAmbiguous || match?.seniorityAmbiguous == true)

    private val flexLabels = mapOf(
        "MODE" to "Outro modo de trabalho",
        "LEVEL" to "Um nível acima",
        "CITY" to "Remota em outra cidade",
        "COUNTRY" to "Remota em outro país"
    )

    private fun build(job: JobPosting, tier: String, flex: String?, languageMismatch: Boolean, ambiguous: Boolean): List<JobBadge> = buildList {
        when (tier) {
            "PARTIAL" -> add(JobBadge("tier", "Parcial"))
            "PARTIAL_LOW" -> add(JobBadge("tier", "Parcial: área a confirmar"))
            "FALLBACK" -> add(JobBadge("tier", "Para completar sua lista"))
            "OUT_OF_PROFILE" -> add(JobBadge("tier", "Fora do seu perfil"))
        }
        flexLabels[flex]?.let { add(JobBadge("flex", it)) }
        if (languageMismatch) add(JobBadge("language", "Em outro idioma"))
        if (job.openings > 1) add(JobBadge("openings", "${job.openings} vagas abertas"))
        job.affirmative?.let { tag ->
            val groups = tag.groups.map { groupLabels[it] ?: it }
            val joined = if (tag.match == "ALL") groups.joinToString(" e ") else groups.joinToString(", ")
            val prefix = if (tag.mode == "EXCLUSIVE") "Vaga afirmativa" else "Incentiva"
            add(JobBadge("affirmative", if (joined.isEmpty()) prefix else "$prefix: $joined"))
        }
        if (ambiguous) add(JobBadge("seniority", "Senioridade ambígua"))
    }
}
