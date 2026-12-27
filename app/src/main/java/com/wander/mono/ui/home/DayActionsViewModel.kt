package com.wander.mono.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.calendar.CalendarActions
import com.wander.mono.core.calendar.CalendarEvent
import com.wander.mono.core.system.AlarmDismiss
import com.wander.mono.core.system.ClockActions
import com.wander.mono.ui.UserMessages
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the day card's rows and buttons do: each hands its event or alarm to the app that takes it. */
@HiltViewModel
class DayActionsViewModel @Inject constructor(
    private val clock: ClockActions,
    private val calendar: CalendarActions,
    private val alarms: AlarmDismiss,
    private val messages: UserMessages,
) : ViewModel() {
    fun openEvent(event: CalendarEvent) {
        messages.report(calendar.open(event))
    }

    /** Opens the event's meeting link. */
    fun join(event: CalendarEvent) {
        messages.report(calendar.join(event))
    }

    /** Shows the event's place in a map app. */
    fun findPlace(event: CalendarEvent) {
        messages.report(calendar.openMap(event))
    }

    fun openCalendar() {
        messages.report(clock.openCalendarAt(System.currentTimeMillis()))
    }

    fun openAlarms() {
        messages.report(clock.openAlarms())
    }

    /** Turns the next alarm off in the clock app, or says why not. */
    fun dismissNextAlarm() {
        viewModelScope.launch {
            // Resolving the clock app's activity reads the package manager: off the main thread.
            val result = withContext(Dispatchers.IO) { alarms.dismissNext() }
            messages.report(result)
        }
    }
}
