package com.watchjobs

import com.watchjobs.model.AffirmativeTag
import com.watchjobs.model.ExperienceLevel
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
            score = 30.0, tier = "FALLBACK", fill = true, languageMismatch = true, flex = "COUNTRY"
        )
        assertEquals(
            listOf(
                "Para completar sua lista",
                "Remota em outro país",
                "Em outro idioma",
                "3 vagas abertas",
                "Vaga afirmativa: mulheres e pessoas negras",
                "Senioridade ambígua"
            ),
            JobBadges.of(item).map { it.text }
        )
    }

    @Test
    fun `each flex has its own badge and language is not duplicated`() {
        val labels = mapOf(
            "MODE" to "Outro modo de trabalho", "LEVEL" to "Um nível acima",
            "CITY" to "Remota em outra cidade", "COUNTRY" to "Remota em outro país"
        )
        labels.forEach { (flex, text) -> assertEquals(listOf(text), JobBadges.of(FeedItem(job(), 1.0, flex = flex)).map { it.text }) }
        assertEquals(listOf("Em outro idioma"), JobBadges.of(FeedItem(job(), 1.0, flex = "LANGUAGE", languageMismatch = true)).map { it.text })
        assertTrue(JobBadges.of(FeedItem(job(), 1.0, flex = "FUTURE")).isEmpty())
    }

    @Test
    fun `preferential ANY groups are comma separated and tiers have labels`() {
        val item = FeedItem(job(affirmative = AffirmativeTag("PREFERENTIAL", listOf("PCD", "LGBTQIA"), "ANY")), 50.0, tier = "OUT_OF_PROFILE")
        assertEquals(listOf("Fora do seu perfil", "Incentiva: PcD, LGBTQIA+"), JobBadges.of(item).map { it.text })
        assertEquals("Parcial", JobBadges.of(FeedItem(job(), 1.0, tier = "PARTIAL")).single().text)
        assertEquals("Parcial: área a confirmar", JobBadges.of(FeedItem(job(), 1.0, tier = "PARTIAL_LOW")).single().text)
        assertEquals("Para completar sua lista", JobBadges.of(FeedItem(job(city = null), 1.0, tier = "FALLBACK")).single().text)
    }

    @Test
    fun `level label shows the range and tolerates unknown levels`() {
        fun label(low: ExperienceLevel?, high: ExperienceLevel?) = job().copy(experienceLevel = low, experienceLevelMax = high).levelLabel
        assertEquals("Júnior–Pleno", label(ExperienceLevel.JUNIOR, ExperienceLevel.MID))
        assertEquals("Master", label(ExperienceLevel.MASTER, null))
        assertEquals("Júnior", label(ExperienceLevel.JUNIOR, ExperienceLevel.JUNIOR))
        assertEquals("Júnior", label(ExperienceLevel.JUNIOR, ExperienceLevel.UNKNOWN))
        assertEquals(null, label(null, ExperienceLevel.MID))
        assertEquals(
            listOf("INTERN", "TRAINEE", "JUNIOR", "MID", "SENIOR", "SPECIALIST", "MASTER", "LEAD", "MANAGER", "DIRECTOR"),
            ExperienceLevel.selectable.map { it.name }
        )
    }
}
