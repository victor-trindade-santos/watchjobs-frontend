package com.watchjobs

import com.watchjobs.model.ExperienceLevel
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
    fun `r3b fields decode and new or unknown levels are tolerated`() {
        val job = """{"id":1,"title":"Dev","organizationName":"Acme","jobUrl":"https://x","sourceName":"s","experienceLevel":"MASTER","experienceLevelMax":"EXECUTIVE"}"""
        val item = json.decodeFromString<FeedItem>("""{"job":$job,"score":1.0,"tier":"FULL","flex":"CITY","fill":true}""")
        assertEquals("CITY", item.flex)
        assertEquals(ExperienceLevel.MASTER, item.job.experienceLevel)
        assertEquals(ExperienceLevel.UNKNOWN, item.job.experienceLevelMax)
        val match = json.decodeFromString<MatchResult>("""{"score":9.0,"flex":"LEVEL","areaFactor":0.85,"locationFactor":0.5}""")
        assertEquals("LEVEL", match.flex)
        assertEquals(0.85, match.areaFactor)
        assertEquals(0.5, match.locationFactor)
        assertNull(json.decodeFromString<MatchResult>("""{"score":9.0}""").areaFactor)
    }

    @Test
    fun `unknown tier value still decodes`() {
        val item = json.decodeFromString<FeedItem>("""{"job":$oldJob,"score":1.0,"tier":"ALGO_NOVO","fill":true,"extra":1}""")
        assertEquals("ALGO_NOVO", item.tier)
        assertEquals(true, item.fill)
    }
}
