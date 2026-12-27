package com.wander.mono.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.data.settings.EnumSetting
import com.wander.mono.data.settings.StoredEnum
import com.wander.mono.ui.components.rememberMonoHaptics

/**
 * A choice among an enum's values under the title: a connected button group while their labels fit on one
 * line at their full width, separate pills on as many lines as they need otherwise ([ChoiceGroup]), so a
 * label is never cut to a couple of letters.
 */
@Composable
fun <E> ChoiceSetting(
    settings: SettingsViewModel,
    setting: EnumSetting<E>,
    @StringRes title: Int,
    label: (E) -> Int,
) where E : Enum<E>, E : StoredEnum {
    ChoiceTextSetting(settings, setting, title) { stringResource(label(it)) }
}

/**
 * [ChoiceSetting] with labels built at run time (a date written in each format, say), each in its own
 * [labelStyle] where that is what is chosen (a clock face).
 */
@Composable
fun <E> ChoiceTextSetting(
    settings: SettingsViewModel,
    setting: EnumSetting<E>,
    @StringRes title: Int,
    labelStyle: @Composable (E) -> TextStyle = { MaterialTheme.typography.labelLarge },
    label: @Composable (E) -> String,
) where E : Enum<E>, E : StoredEnum {
    val selected = settings.collect(setting) ?: return
    val values = setting.values
    SettingBlock(stringResource(title), Modifier.selectableGroup()) {
        ChoiceGroup(values.size, values.indexOf(selected), Modifier.fillMaxWidth()) { index, shapes ->
            val value = values[index]
            ChoiceButton(value == selected, label(value), labelStyle(value), shapes) { settings.set(setting, value) }
        }
    }
}

/**
 * One value as a toggle button: [shapes] connect it to its neighbours in a row, null keeps the
 * standalone pill. Its label takes a second line rather than an ellipsis when it is alone too wide.
 */
@Composable
private fun ChoiceButton(
    checked: Boolean,
    label: String,
    style: TextStyle,
    shapes: ToggleButtonShapes?,
    onClick: () -> Unit,
) {
    val haptics = rememberMonoHaptics()
    // One call either way: a connected group turning into pills only reshapes its buttons, it never
    // swaps them for new nodes while they are being laid out.
    val standalone = ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight)
    ToggleButton(
        checked = checked,
        onCheckedChange = {
            haptics.segment()
            onClick()
        },
        modifier = Modifier.heightIn(min = 46.dp).semantics { role = Role.RadioButton },
        shapes = shapes ?: standalone,
        // Unchecked choices sit a step above the group's strip, so they read as buttons on it.
        colors = ToggleButtonDefaults.toggleButtonColors(MaterialTheme.colorScheme.surfaceContainerHighest),
        // Side by side, what is left of the row goes between the labels; alone, a pill needs its own room.
        contentPadding = PaddingValues(horizontal = if (shapes == null) 16.dp else 6.dp, vertical = 8.dp),
    ) {
        Text(label, style = style, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}
