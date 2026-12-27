package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import com.wander.mono.R
import com.wander.mono.data.settings.BadgeSettings
import com.wander.mono.data.settings.LiveActivitySettings
import com.wander.mono.data.settings.PreviewSettings

/**
 * How an app with notifications shows it on home: how many, its latest one underneath, and which ongoing
 * ones become live activities on the bar.
 */
@Composable
fun NotificationSection(settings: SettingsViewModel) {
    SettingsGroup(R.string.settings_notifications) {
        SwitchSetting(
            settings,
            BadgeSettings.ShowCounts,
            title = R.string.settings_badge_counts,
            summary = R.string.settings_badge_counts_short,
        )
        SwitchSetting(
            settings,
            PreviewSettings.ShowPreviews,
            title = R.string.settings_previews_show,
            summary = R.string.settings_previews_short,
        )
        ToggleChipsSetting(
            settings,
            chips = listOf(
                ToggleChip(LiveActivitySettings.LiveUpdates, R.string.settings_live_updates),
                ToggleChip(LiveActivitySettings.Timers, R.string.settings_live_timers),
                ToggleChip(LiveActivitySettings.Navigation, R.string.settings_live_navigation),
            ),
            title = R.string.settings_live_rows,
        )
    }
}
