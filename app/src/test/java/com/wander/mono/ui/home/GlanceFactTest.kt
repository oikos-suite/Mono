package com.wander.mono.ui.home

import com.wander.mono.core.calendar.CalendarAgenda
import com.wander.mono.core.calendar.CalendarEvent
import com.wander.mono.core.system.BatteryState
import com.wander.mono.data.settings.ClockLook
import com.wander.mono.data.settings.GlanceLines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GlanceFactTest {
    private val now = 1_000_000_000L
    private val minute = 60_000L
    private val hour = 60 * minute
    private val low = BatteryState(9, charging = false)
    private val charging = BatteryState(60, charging = true)

    private fun event(id: Long, begin: Long, end: Long = begin + hour) =
        CalendarEvent(id, "Event $id", begin, end, allDay = false, declined = false)

    private fun agenda(vararg events: CalendarEvent) = CalendarAgenda(events.toList(), at = 0)

    private fun fact(glance: Glance, dayOpen: Boolean = false, simple: Boolean = false) =
        glanceFact(glance, dayOpen, simple)

    @Test
    fun `with nothing to say the line is the date`() {
        assertEquals(GlanceFact.Date, fact(Glance(now)))
    }

    @Test
    fun `the event comes before the alarm, and the alarm before a charging battery`() {
        val dentist = event(1, now + 40 * minute)
        val all = Glance(now, nextAlarm = now + 7 * hour, agenda = agenda(dentist), battery = charging)
        assertEquals(GlanceFact.Event(dentist), fact(all))
        assertEquals(GlanceFact.Alarm(now + 7 * hour), fact(all.copy(agenda = null)))
        assertEquals(GlanceFact.Battery(charging), fact(all.copy(agenda = null, nextAlarm = null)))
    }

    @Test
    fun `an alarm too far to count down to leaves the line to the date`() {
        assertEquals(GlanceFact.Date, fact(Glance(now, nextAlarm = now + 13 * hour)))
    }

    @Test
    fun `a dying battery comes first, unless something starts any minute`() {
        val later = Glance(now, agenda = agenda(event(1, now + 40 * minute)), battery = low)
        assertEquals(GlanceFact.Battery(low), fact(later))
        val soon = event(2, now + 10 * minute)
        assertEquals(GlanceFact.Event(soon), fact(later.copy(agenda = agenda(soon))))
    }

    @Test
    fun `a mode says so before anything else, focus before quiet`() {
        val quiet = Glance(now, battery = low, quiet = true)
        assertEquals(GlanceFact.Quiet, fact(quiet))
        assertEquals(GlanceFact.Quiet, fact(quiet, dayOpen = true))
        assertEquals(GlanceFact.Focused, fact(quiet.copy(focused = true)))
    }

    @Test
    fun `with the day out the line is its date, even when the date is off`() {
        val glance = Glance(now, nextAlarm = now + hour, look = ClockLook(lines = GlanceLines(date = false)))
        assertEquals(GlanceFact.Date, fact(glance, dayOpen = true))
    }

    @Test
    fun `the simple preset never says more than the date`() {
        val glance = Glance(now, nextAlarm = now + hour, battery = low)
        assertEquals(GlanceFact.Date, fact(glance, simple = true))
        assertNull(fact(glance.copy(look = ClockLook(lines = GlanceLines(date = false))), simple = true))
    }

    @Test
    fun `what is switched off is not said`() {
        val off = ClockLook(lines = GlanceLines(date = false, alarm = false, event = false, battery = false))
        val glance = Glance(now, now + hour, agenda(event(1, now + hour)), low, look = off)
        assertNull(fact(glance))
        assertEquals(GlanceFact.Date, fact(glance.copy(look = ClockLook(lines = off.lines.copy(date = true)))))
    }

    @Test
    fun `an event under way shows until the next one is close`() {
        val meeting = event(2, begin = 0, end = 60 * minute)
        val later = event(3, begin = 45 * minute, end = 90 * minute)
        assertEquals(meeting, glanceEvent(agenda(meeting, later), now = 10 * minute))
        assertEquals(later, glanceEvent(agenda(meeting, later), now = 30 * minute))
        assertNull(glanceEvent(null, now = 0))
    }

    @Test
    fun `an all-day, declined or ended event is never the one under way`() {
        val allDay = CalendarEvent(4, "Holiday", begin = 0, end = 100, allDay = true, declined = false)
        val declined = CalendarEvent(5, "No", begin = 0, end = 100, allDay = false, declined = true)
        val ended = CalendarEvent(6, "Done", begin = 0, end = 50, allDay = false, declined = false)
        assertNull(currentEvent(listOf(allDay, declined, ended), now = 50))
    }

    @Test
    fun `minutes until an event round up and stop at zero`() {
        assertEquals(1, minutesUntil(begin = 60_000, now = 30_000))
        assertEquals(20, minutesUntil(begin = 20 * minute, now = 0))
        assertEquals(0, minutesUntil(begin = 0, now = 5_000))
    }
}
