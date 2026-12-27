package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.wander.mono.R
import com.wander.mono.data.settings.DrawerBackground
import com.wander.mono.data.settings.DrawerSettings

/**
 * What the app drawer is drawn on (bare or blurred wallpaper, tint or solid), whether new apps
 * gather at the top and which edge its letter rail is on. Its order is switched from the drawer's
 * own list options, where its effect shows.
 */
@Composable
fun DrawerSection(settings: SettingsViewModel) {
    // The rail moves to the start edge: the left, or the right in a right-to-left language.
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    SettingsGroup(R.string.drawer_settings_title) {
        ChoiceSetting(settings, DrawerSettings.Background, R.string.drawer_background) { background ->
            when (background) {
                DrawerBackground.None -> R.string.drawer_background_none
                DrawerBackground.SoftBlur -> R.string.drawer_background_soft_blur
                DrawerBackground.Scrim -> R.string.drawer_background_scrim
                DrawerBackground.Solid -> R.string.drawer_background_solid
            }
        }
        SwitchSetting(
            settings,
            DrawerSettings.NewApps,
            title = R.string.drawer_new_apps,
            summary = R.string.drawer_new_apps_short,
        )
        SwitchSetting(
            settings,
            DrawerSettings.RailAtStart,
            title = if (ltr) R.string.drawer_rail_left else R.string.drawer_rail_right,
            summary = if (ltr) R.string.drawer_rail_left_short else R.string.drawer_rail_right_short,
        )
    }
}
