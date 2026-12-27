package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import com.wander.mono.R
import com.wander.mono.data.settings.HomeLookSettings
import com.wander.mono.data.settings.LIST_POSITION_STEP
import com.wander.mono.ui.home.densityLabel
import com.wander.mono.ui.home.listPositionLabel

/** How roomy home's rows are, where a short list sits, and where the clock does. */
@Composable
fun HomeLookSection(settings: SettingsViewModel) {
    SettingsGroup(R.string.settings_home_look) {
        ChoiceSetting(settings, HomeLookSettings.Density, R.string.settings_row_density, R.drawable.sym_view_agenda) {
            densityLabel(it)
        }
        SliderSetting(
            settings,
            HomeLookSettings.ListPosition,
            title = R.string.settings_list_position,
            step = LIST_POSITION_STEP,
            icon = R.drawable.sym_height,
        ) { listPositionLabel(it) }
        SwitchSetting(
            settings,
            HomeLookSettings.Reachable,
            title = R.string.settings_reachable_layout,
            icon = R.drawable.sym_swipe,
        )
    }
}
