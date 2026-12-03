package com.watchjobs

import com.watchjobs.model.FeedItem
import com.watchjobs.model.MatchResult
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class FeedModelJsonTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val oldJob = """{"id":1,"title":"Dev","organizationName":"Acme","jobUrl":"https://x","sourceName":"s"}"""

    @Test
    fun `old payload without new fields decodes with defaults`() {
        val item = json.decodeFromString<FeedItem>("""{"job":$oldJob,"score":50.0}""")
        assertEquals("FULL", item.tier)
        assertFalse(item.fill)
        assertFalse(item.languageMismatch)
        assertNull(item.locationTier)
        assertEquals(1, item.job.openings)
        assertNull(item.job.affirmative)
        val match = json.decodeFromString<MatchResult>("""{"score":10.0,"criteria":[{"key":"location","weight":10,"applicable":true,"value":0.3,"points":3.0,"detail":"x"}]}""")
        assertEquals("FULL", match.tier)
        assertEquals(1.0, match.penalty)
        assertEquals("Local", match.criteria.single().label)
        assertNull(match.criteria.single().missing)
    }

    @Test
    fun `unknown tier value still decodes`() {
        val item = json.decodeFromString<FeedItem>("""{"job":$oldJob,"score":1.0,"tier":"ALGO_NOVO","fill":true,"extra":1}""")
        assertEquals("ALGO_NOVO", item.tier)
        assertEquals(true, item.fill)
    }
}
