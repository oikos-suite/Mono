package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import com.wander.mono.R
import com.wander.mono.data.settings.MediaSettings
import com.wander.mono.data.settings.PausedHide

/** The player on the bar: whether it shows, then how it opens, its swipe and how long it stays paused. */
@Composable
fun MediaSection(settings: SettingsViewModel) = SettingsGroup(R.string.settings_media) { MediaRows(settings) }

/** The rows of [MediaSection], which the player's own sheet shows too. */
@Composable
internal fun MediaRows(settings: SettingsViewModel) {
    val shown = settings.collect(MediaSettings.ShowPlayer) ?: return
    SwitchSetting(
        settings,
        MediaSettings.ShowPlayer,
        title = R.string.settings_media_show,
        summary = R.string.settings_media_show_short,
    )
    Fold(shown) {
        SwitchSetting(
            settings,
            MediaSettings.ExpandedByDefault,
            title = R.string.settings_media_expanded,
            summary = R.string.settings_media_expanded_short,
        )
    }
    Fold(shown) {
        SwitchSetting(
            settings,
            MediaSettings.SwipeToSkip,
            title = R.string.settings_media_swipe,
            summary = R.string.settings_media_swipe_short,
        )
    }
    Fold(shown) {
        ChoiceSetting(settings, MediaSettings.PausedHideAfter, R.string.settings_media_paused) { after ->
            when (after) {
                PausedHide.FiveMinutes -> R.string.settings_media_paused_5
                PausedHide.TenMinutes -> R.string.settings_media_paused_10
                PausedHide.ThirtyMinutes -> R.string.settings_media_paused_30
                PausedHide.Never -> R.string.settings_media_paused_never
            }
        }
    }
}
