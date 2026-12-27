package com.wander.mono.ui.drawer

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class InstalledAgoTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val now = LocalDateTime.of(2026, 12, 27, 0, 30)

    private fun ago(then: LocalDateTime) = installedAgo(at(then), at(now), zone)

    private fun at(time: LocalDateTime) = time.atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `days turn at midnight, not after 24 hours`() {
        assertEquals(Ago(0, ChronoUnit.DAYS), ago(now.minusMinutes(20)))
        assertEquals(Ago(1, ChronoUnit.DAYS), ago(now.minusHours(1)))
    }

    @Test
    fun `the largest unit that fits is the one told`() {
        assertEquals(Ago(6, ChronoUnit.DAYS), ago(now.minusDays(6)))
        assertEquals(Ago(2, ChronoUnit.WEEKS), ago(now.minusDays(20)))
        assertEquals(Ago(3, ChronoUnit.MONTHS), ago(now.minusMonths(3).minusDays(2)))
        assertEquals(Ago(1, ChronoUnit.YEARS), ago(now.minusMonths(20)))
    }

    @Test
    fun `an app installed by a clock running ahead came today`() {
        assertEquals(Ago(0, ChronoUnit.DAYS), ago(now.plusDays(2)))
    }
}
