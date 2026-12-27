package com.wander.mono.ui.home

import com.wander.mono.core.calendar.CalendarEvent
import com.wander.mono.core.system.canOfferAlarmDismiss

/** One row of the day card. */
internal sealed interface DayEntry {
    /** [action] is the one thing worth doing about it from home; [next] the event that leads the card. */
    data class Event(val event: CalendarEvent, val next: Boolean, val action: EventAction?) : DayEntry

    /** The next alarm; [canDismiss] while the clock app would turn it off. */
    data class Alarm(val at: Long, val canDismiss: Boolean) : DayEntry

    /** Nothing is coming; the calendar itself is a tap away. [known] is false while Mono may not read it. */
    data class Nothing(val known: Boolean) : DayEntry
}

/** What an event offers from home: its meeting, or the way to its place. */
internal enum class EventAction { Join, Directions }

/**
 * The day ahead as the card lists it: the next few events, the first still to end leading, then the
 * alarm. With neither, one row says so and leads to the calendar.
 */
internal fun dayEntries(glance: Glance): List<DayEntry> {
    val agenda = glance.agenda
    val events = agenda?.events.orEmpty().filter { it.end > glance.now }.take(DAY_EVENTS)
    val next = events.firstOrNull { !it.allDay }
    val listed = events.map { event ->
        val action = when {
            event.meetingUrl != null -> EventAction.Join
            event.location != null && agenda?.canOpenMaps == true -> EventAction.Directions
            else -> null
        }
        DayEntry.Event(event, next = event == next, action = action)
    }
    val alarm = glance.nextAlarm?.let { DayEntry.Alarm(it, canOfferAlarmDismiss(it, glance.now)) }
    return (listed + listOfNotNull(alarm)).ifEmpty { listOf(DayEntry.Nothing(known = agenda != null)) }
}

/** How many events the card lists: the ones a glance is for. */
internal const val DAY_EVENTS = 4
