package com.wander.mono.ui.home

import com.wander.mono.core.calendar.CalendarAgenda
import com.wander.mono.core.calendar.CalendarEvent
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DayPlanTest {
    private val now = 1_000_000_000L
    private val hour = 3_600_000L

    private fun event(id: Long, begin: Long = now + id * hour, allDay: Boolean = false) =
        CalendarEvent(id, "Event $id", begin, begin + hour, allDay, declined = false)

    private fun events(glance: Glance) = dayEntries(glance).filterIsInstance<DayEntry.Event>()

    @Test
    fun `the card lists the next few events, then the alarm`() {
        val agenda = CalendarAgenda((1L..6L).map { event(it) }, at = 0)
        val entries = dayEntries(Glance(now, nextAlarm = now + 9 * hour, agenda = agenda))
        assertEquals(DAY_EVENTS + 1, entries.size)
        assertEquals(now + 9 * hour, (entries.last() as DayEntry.Alarm).at)
    }

    @Test
    fun `the first event with a time leads, not the all-day one above it`() {
        val holiday = event(1, begin = now - hour / 2, allDay = true)
        val lunch = event(2)
        val dinner = event(3)
        val listed = events(Glance(now, agenda = CalendarAgenda(listOf(holiday, lunch, dinner), at = 0)))
        assertEquals(listOf(false, true, false), listed.map { it.next })
    }

    @Test
    fun `an event that ended since the calendar was read is gone`() {
        val over = event(1, begin = now - 2 * hour)
        val glance = Glance(now, agenda = CalendarAgenda(listOf(over), at = 0))
        assertEquals(listOf(DayEntry.Nothing(known = true)), dayEntries(glance))
    }

    @Test
    fun `an event offers its meeting first, then the way there when an app can show it`() {
        val call = event(1).copy(location = "Room 4", meetingUrl = "https://meet.example.org/a")
        val dinner = event(2).copy(location = "12 High Street")
        val agenda = CalendarAgenda(listOf(call, dinner), at = 0, canOpenMaps = true)
        val actions = events(Glance(now, agenda = agenda)).map { it.action }
        assertEquals(listOf(EventAction.Join, EventAction.Directions), actions)
        val noMaps = agenda.copy(canOpenMaps = false)
        assertEquals(listOf(EventAction.Join, null), events(Glance(now, agenda = noMaps)).map { it.action })
    }

    @Test
    fun `an empty day says so, and says when Mono may not read the calendar`() {
        assertEquals(listOf(DayEntry.Nothing(known = false)), dayEntries(Glance(now)))
        val empty = CalendarAgenda(emptyList(), at = 0)
        assertEquals(listOf(DayEntry.Nothing(known = true)), dayEntries(Glance(now, agenda = empty)))
    }

    @Test
    fun `tomorrow starts at local midnight`() {
        val paris = ZoneId.of("Europe/Paris")
        fun at(day: Int, hour: Int) = ZonedDateTime.of(2026, 12, day, hour, 30, 0, 0, paris).toInstant().toEpochMilli()
        assertTrue(isTomorrow(at(28, 0), at(27, 23), paris))
        assertFalse(isTomorrow(at(27, 23), at(27, 0), paris))
    }
}
