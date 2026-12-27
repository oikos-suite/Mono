package com.wander.mono.core.calendar

/**
 * One occurrence of a calendar event. [begin] and [end] are epoch millis in local time terms: an
 * all-day event runs from local midnight to local midnight, not from UTC midnight as stored.
 */
data class CalendarEvent(
    val eventId: Long,
    /** Blank when the event has no title; the UI shows its own placeholder text then. */
    val title: String,
    val begin: Long,
    val end: Long,
    val allDay: Boolean,
    /** The user is an attendee and said no. */
    val declined: Boolean,
    /** Where it takes place, as typed; null when blank. */
    val location: String? = null,
    /** A video-meeting link found in its location or description, for Join. */
    val meetingUrl: String? = null,
)

/**
 * What the line under the clock and the day card show: the upcoming [events] and when they were read
 * ([at]). [canOpenMaps] says an app can show a place, so an event's location may offer the way there.
 */
data class CalendarAgenda(
    val events: List<CalendarEvent>,
    val at: Long,
    val canOpenMaps: Boolean = false,
)
