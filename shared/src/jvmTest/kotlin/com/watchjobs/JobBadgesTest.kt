package com.watchjobs

import com.watchjobs.model.AffirmativeTag
import com.watchjobs.model.FeedItem
import com.watchjobs.model.JobPosting
import com.watchjobs.ui.feed.JobBadges
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JobBadgesTest {
    private fun job(openings: Int = 1, affirmative: AffirmativeTag? = null, ambiguous: Boolean = false, city: String? = "Curitiba") = JobPosting(
        id = 1, title = "Dev", organizationName = "Acme", jobUrl = "https://x", sourceName = "src", locationCity = city,
        openings = openings, affirmative = affirmative, seniorityAmbiguous = ambiguous
    )

    @Test
    fun `full job without extras has no badges`() {
        assertTrue(JobBadges.of(FeedItem(job(), 80.0)).isEmpty())
    }

    @Test
    fun `all badges come in the fixed order`() {
        val item = FeedItem(
            job(openings = 3, affirmative = AffirmativeTag("EXCLUSIVE", listOf("WOMAN", "BLACK"), "ALL"), ambiguous = true),
            score = 30.0, tier = "FALLBACK", fill = true, languageMismatch = true
        )
        assertEquals(
            listOf(
                "Último recurso: fora da sua cidade",
                "Em outro idioma",
                "3 vagas abertas",
                "Vaga afirmativa: mulheres e pessoas negras",
                "Senioridade ambígua"
            ),
            JobBadges.of(item).map { it.text }
        )
    }

    @Test
    fun `preferential ANY groups are comma separated and tiers have labels`() {
        val item = FeedItem(job(affirmative = AffirmativeTag("PREFERENTIAL", listOf("PCD", "LGBTQIA"), "ANY")), 50.0, tier = "OUT_OF_PROFILE")
        assertEquals(listOf("Fora do seu perfil", "Incentiva: PcD, LGBTQIA+"), JobBadges.of(item).map { it.text })
        assertEquals("Parcial", JobBadges.of(FeedItem(job(), 1.0, tier = "PARTIAL")).single().text)
        assertEquals("Parcial: área a confirmar", JobBadges.of(FeedItem(job(), 1.0, tier = "PARTIAL_LOW")).single().text)
        assertEquals("Último recurso: sem cidade informada", JobBadges.of(FeedItem(job(city = null), 1.0, tier = "FALLBACK")).single().text)
    }
}
