package com.wander.mono.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.calendar.CalendarEvents
import com.wander.mono.core.system.Battery
import com.wander.mono.core.system.SystemTime
import com.wander.mono.data.settings.SettingsStore
import com.wander.mono.data.settings.clockLook
import com.wander.mono.ui.home.Glance
import com.wander.mono.ui.home.alarmWithinDay
import com.wander.mono.ui.home.glanceBattery
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * The live clock preview at the top of the Home page: the real time, alarm, next event and battery, in the
 * clock settings as they are being changed. Null until first read.
 */
@HiltViewModel
class ClockPreviewViewModel @Inject constructor(
    time: SystemTime,
    battery: Battery,
    calendar: CalendarEvents,
    settings: SettingsStore,
) : ViewModel() {
    val glance: StateFlow<Glance?> = combine(
        combine(time.now, time.nextAlarm, calendar.agenda) { now, alarm, agenda ->
            Glance(now, alarmWithinDay(alarm, now), agenda)
        },
        battery.state,
        settings.clockLook(),
    ) { base, power, look ->
        base.copy(battery = glanceBattery(power), look = look)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
