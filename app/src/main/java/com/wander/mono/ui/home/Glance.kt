package com.wander.mono.ui.home

import com.wander.mono.core.calendar.CalendarAgenda
import com.wander.mono.core.calendar.CalendarEvent
import com.wander.mono.core.calendar.headerEvent
import com.wander.mono.core.system.BatteryState
import com.wander.mono.core.system.LOW_BATTERY_PERCENT
import com.wander.mono.core.system.isWorthShowing
import com.wander.mono.data.settings.ClockLook
import java.util.concurrent.TimeUnit

/**
 * What the head of home knows: the current time, the next alarm (epoch millis, only within a day),
 * the coming events, the battery when worth a word, and whether home is [quiet] or [focused] on one
 * app. The line under the clock says one of these ([glanceFact]); the day card, a tap away, the rest.
 * [look] is the user's clock style and what they let the line say.
 */
data class Glance(
    val now: Long,
    val nextAlarm: Long? = null,
    val agenda: CalendarAgenda? = null,
    val battery: BatteryState? = null,
    val quiet: Boolean = false,
    val focused: Boolean = false,
    val look: ClockLook = ClockLook(),
)

/** The one thing the line under the clock says. */
internal sealed interface GlanceFact {
    data object Quiet : GlanceFact

    data object Focused : GlanceFact

    data class Event(val event: CalendarEvent) : GlanceFact

    data class Alarm(val at: Long) : GlanceFact

    data class Battery(val state: BatteryState) : GlanceFact

    data object Date : GlanceFact
}

/**
 * The most useful of what [glance] knows and the user lets the line say: the mode home is in, a
 * battery about to die (unless something starts any minute), the event, the alarm once it is close
 * enough to count down to, the battery charging or saving, and otherwise the date. While the day card
 * is out ([dayOpen]) the rest is on it, so the line is its date; the large, simple preset ([simple])
 * never says more than that. Null when the user wants none of it.
 */
internal fun glanceFact(glance: Glance, dayOpen: Boolean, simple: Boolean): GlanceFact? {
    val lines = glance.look.lines
    val date = GlanceFact.Date.takeIf { lines.date }
    val event = glanceEvent(glance.agenda, glance.now)?.takeIf { lines.event }
    val alarm = glance.nextAlarm?.takeIf { lines.alarm && alarmCountdownMinutes(it, glance.now) != null }
    val battery = glance.battery?.takeIf { lines.battery }
    val dying = battery != null && battery.isLow() && !startsSoon(event, glance.now)
    return when {
        glance.focused -> GlanceFact.Focused
        glance.quiet -> GlanceFact.Quiet
        dayOpen -> GlanceFact.Date
        simple -> date
        dying -> GlanceFact.Battery(battery)
        event != null -> GlanceFact.Event(event)
        alarm != null -> GlanceFact.Alarm(alarm)
        battery != null -> GlanceFact.Battery(battery)
        else -> date
    }
}

private fun startsSoon(event: CalendarEvent?, now: Long): Boolean =
    event != null && event.begin > now && event.begin - now <= IMMINENT_MS

/** Running out, with nothing feeding it: the one fact that asks for something. */
internal fun BatteryState.isLow(): Boolean = !charging && percent <= LOW_BATTERY_PERCENT

/**
 * The line's event: the next one when it starts soon ([IMMINENT_MS]); otherwise the one under way, if
 * any, so the line says how long it runs; otherwise the next one within the header's window.
 */
internal fun glanceEvent(agenda: CalendarAgenda?, now: Long): CalendarEvent? {
    if (agenda == null) return null
    val next = headerEvent(agenda.events, now)
    val imminent = next != null && next.begin - now <= IMMINENT_MS
    return if (imminent) next else currentEvent(agenda.events, now) ?: next
}

/** The timed event under way that ends first: the one the user is most likely in. */
internal fun currentEvent(events: List<CalendarEvent>, now: Long): CalendarEvent? = events
    .filter { !it.allDay && !it.declined && it.begin <= now && it.end > now }
    .minByOrNull { it.end }

/** The next alarm only when it rings within the next 24 hours (spec 4.2); a far one is noise. */
internal fun alarmWithinDay(alarm: Long?, now: Long): Long? =
    alarm?.takeIf { it >= now && it - now <= ALARM_HORIZON_MS }

/**
 * How long until [alarm] rings, in whole minutes rounded up, when it rings within
 * [COUNTDOWN_HORIZON_MS]: the night's sleep, or a nap. Null for a later or missing alarm.
 */
internal fun alarmCountdownMinutes(alarm: Long?, now: Long): Long? {
    val left = alarm?.minus(now)?.takeIf { it in 0..COUNTDOWN_HORIZON_MS } ?: return null
    return (left + MINUTE_MS - 1) / MINUTE_MS
}

/** Whole minutes left, rounded up so an event at 14:00 reads "in 1 min" at 13:59:30. */
internal fun minutesUntil(begin: Long, now: Long): Int {
    val left = begin - now
    if (left <= 0) return 0
    return ((left + MINUTE_MS - 1) / MINUTE_MS).toInt()
}

/** The battery only when low, charging or saving. */
internal fun glanceBattery(state: BatteryState?): BatteryState? = state?.takeIf { it.isWorthShowing() }

private val ALARM_HORIZON_MS = TimeUnit.DAYS.toMillis(1)

/** Within this, the next event outranks the one under way: it is time to go. */
private val IMMINENT_MS = TimeUnit.MINUTES.toMillis(15)

/** Within this the alarm says how long is left; further out a countdown is noise. */
private val COUNTDOWN_HORIZON_MS = TimeUnit.HOURS.toMillis(12)

private val MINUTE_MS = TimeUnit.MINUTES.toMillis(1)
