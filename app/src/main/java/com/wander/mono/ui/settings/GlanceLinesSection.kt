package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import com.wander.mono.R
import com.wander.mono.data.settings.ClockSettings

/**
 * What the line under the clock may say. One fact shows at a time, the nearest in time, so the choice is
 * which ones may; upcoming events come with the calendar's own switch.
 */
@Composable
fun GlanceLinesSection(settings: SettingsViewModel) {
    SettingsGroup(R.string.settings_glance_lines) {
        ToggleChipsSetting(
            settings,
            chips = listOf(
                ToggleChip(ClockSettings.ShowDate, R.string.settings_glance_date),
                ToggleChip(ClockSettings.ShowAlarm, R.string.settings_glance_alarm),
                ToggleChip(ClockSettings.ShowEvent, R.string.settings_glance_event),
                ToggleChip(ClockSettings.ShowBattery, R.string.settings_glance_battery),
            ),
            note = R.string.settings_glance_note,
        )
        CalendarSwitch()
    }
}
