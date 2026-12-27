package com.wander.mono.ui.quiet

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class QuietChoicesTest {
    private val zone = ZoneId.of("Europe/Paris")

    private fun at(time: String): ZonedDateTime = LocalDateTime.parse(time).atZone(zone)

    private fun until(now: String, length: QuietLength): ZonedDateTime? =
        quietChoices(at(now)).firstOrNull { it.length == length }
            ?.let { Instant.ofEpochMilli(it.until).atZone(zone) }

    @Test
    fun `counts minutes from now`() {
        assertEquals(at("2026-12-27T15:00:00"), until("2026-12-27T14:00:00", QuietLength.Minutes(60)))
    }

    @Test
    fun `offers the evening while it is to come`() {
        assertEquals(at("2026-12-27T20:00:00"), until("2026-12-27T14:00:00", QuietLength.Evening))
    }

    @Test
    fun `leaves the evening out once it is near or past`() {
        assertEquals(null, until("2026-12-27T19:40:00", QuietLength.Evening))
        assertEquals(null, until("2026-12-27T22:00:00", QuietLength.Evening))
    }

    @Test
    fun `in the small hours only the morning is worth waiting for`() {
        assertEquals(null, until("2026-12-28T02:00:00", QuietLength.Evening))
        assertEquals(at("2026-12-28T07:00:00"), until("2026-12-28T02:00:00", QuietLength.Morning))
    }

    @Test
    fun `the morning is tomorrow's once today's has begun`() {
        assertEquals(at("2026-12-28T07:00:00"), until("2026-12-27T07:00:00", QuietLength.Morning))
    }

    @Test
    fun `the morning keeps its hour through a change of clocks`() {
        assertEquals(at("2026-03-29T07:00:00"), until("2026-03-28T23:00:00", QuietLength.Morning))
    }

    @Test
    fun `no end comes last and has none`() {
        assertEquals(QuietChoice(QuietLength.Open, 0L), quietChoices(at("2026-12-27T14:00:00")).last())
    }
}
