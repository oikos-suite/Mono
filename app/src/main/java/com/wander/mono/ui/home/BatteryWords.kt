package com.wander.mono.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wander.mono.R
import com.wander.mono.core.system.BatteryState

/** The battery as the line and the day card write it: its symbol, its level and what is going on with it. */
internal class BatteryWords(@param:DrawableRes val icon: Int, val level: String, @param:StringRes val state: Int)

/** Under battery saver the leaf stands in for the battery, unless a charger is feeding it. */
@Composable
internal fun batteryWords(battery: BatteryState): BatteryWords {
    val (icon, state) = when {
        battery.charging -> R.drawable.sym_battery_charging_full to R.string.glance_battery_charging
        battery.saver -> R.drawable.sym_eco to R.string.glance_battery_saver
        else -> R.drawable.sym_battery_full to R.string.glance_battery_low
    }
    return BatteryWords(icon, stringResource(R.string.glance_battery_percent, battery.percent), state)
}
