package com.wander.mono.ui.settings

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.data.settings.BooleanSetting
import com.wander.mono.ui.components.rememberMonoHaptics

/** One on/off part of a [ToggleChipsSetting]: its setting and its short name. */
internal class ToggleChip(val setting: BooleanSetting, @param:StringRes val label: Int)

/**
 * Several on/off settings of one thing (what shows under the clock, the kinds of live activity) as chips
 * under one title, seen at a glance where a switch each would be a column of near-identical rows.
 */
@Composable
internal fun ToggleChipsSetting(
    settings: SettingsViewModel,
    chips: List<ToggleChip>,
    @StringRes title: Int? = null,
    @StringRes note: Int? = null,
) {
    val values = chips.map { settings.collect(it.setting) }
    if (values.any { it == null }) return
    SettingBlock(title?.let { stringResource(it) }) {
        ChipFlow {
            chips.forEachIndexed { index, chip ->
                PickChip(stringResource(chip.label), values[index] == true) { settings.set(chip.setting, it) }
            }
        }
        if (note != null) SettingNote(stringResource(note), Modifier.padding(top = 12.dp))
    }
}

/** The favourites as chips to pick a few of them: those of quiet mode, of a routine. */
@Composable
internal fun AppChips(apps: List<LaunchableApp>, picked: Set<AppKey>, onPick: (AppKey, Boolean) -> Unit) {
    ChipFlow {
        apps.forEach { app -> PickChip(app.label, app.key in picked) { onPick(app.key, it) } }
    }
}

@Composable
private fun ChipFlow(chips: @Composable () -> Unit) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { chips() }
}

/** A chip that is on or off; its check makes room for itself as it comes on. */
@Composable
private fun PickChip(label: String, on: Boolean, onPick: (Boolean) -> Unit) {
    val motion = MaterialTheme.motionScheme
    val haptics = rememberMonoHaptics()
    FilterChip(
        selected = on,
        onClick = {
            haptics.segment()
            onPick(!on)
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = {
            AnimatedVisibility(
                on,
                enter = expandHorizontally(motion.fastSpatialSpec()) + scaleIn(motion.fastSpatialSpec()),
                exit = shrinkHorizontally(motion.fastSpatialSpec()) + scaleOut(motion.fastSpatialSpec()),
            ) {
                Icon(painterResource(R.drawable.sym_check), null, Modifier.size(FilterChipDefaults.IconSize))
            }
        },
        shape = RoundedCornerShape(if (on) 20.dp else 12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            labelColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = null,
        modifier = Modifier.semantics { role = Role.Checkbox },
    )
}
