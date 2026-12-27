package com.wander.mono.ui.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.data.settings.BooleanSetting
import com.wander.mono.ui.components.CheckSwitch
import com.wander.mono.ui.components.SegmentedColumn

/** A titled group of setting rows, drawn as one segmented card. */
@Composable
fun SettingsGroup(@StringRes title: Int, content: @Composable () -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        SettingsLabel(title)
        SegmentedColumn(content = content)
    }
}

/** What the group under it is about, as its heading. */
@Composable
internal fun SettingsLabel(@StringRes title: Int, modifier: Modifier = Modifier) {
    Text(
        stringResource(title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

/**
 * The one line every setting is: its [title], a short [summary] where the title needs one, and what stands
 * at its end ([trailing]: a switch, where it is now). Only a row that leads somewhere has something
 * [leading]. Transparent: the group's segmented strips are its container.
 */
@Composable
internal fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    leading: (@Composable () -> Unit)? = null,
    danger: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    ListItem(
        colors = settingRowColors(),
        leadingContent = leading,
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = trailing,
        modifier = modifier.heightIn(min = 68.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun settingRowColors(): ListItemColors = ListItemDefaults.colors(containerColor = Color.Transparent)

/** Where a setting stands, at the end of its row or of its block's title. */
@Composable
internal fun SettingValue(value: String) {
    Text(
        value,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.widthIn(max = ValueWidth),
    )
}

/** An on/off setting: the whole row toggles it. [summary] is one short line, only where the title needs it. */
@Composable
fun SwitchSetting(
    settings: SettingsViewModel,
    setting: BooleanSetting,
    @StringRes title: Int,
    @StringRes summary: Int? = null,
) {
    val checked = settings.collect(setting) ?: return
    SwitchRow(checked, { settings.set(setting, it) }, title, summary)
}

/**
 * An on/off row whose change goes through a feature's own logic (a permission, a side effect)
 * rather than straight to the store as [SwitchSetting] does.
 */
@Composable
fun SwitchRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    @StringRes title: Int,
    @StringRes summary: Int? = null,
) = SwitchRow(checked, onCheckedChange, stringResource(title), summary?.let { stringResource(it) })

/** [SwitchRow] with words built at run time. */
@Composable
internal fun SwitchRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit, title: String, summary: String?) {
    SettingRow(
        title,
        Modifier.toggleable(checked, role = Role.Switch, onValueChange = onCheckedChange),
        summary,
    ) { CheckSwitch(checked) }
}

/**
 * A row that leads somewhere when tapped: a sheet, Android's page to grant an access. [value] is where it
 * stands now, or what a tap does; [danger] removes something.
 */
@Composable
fun ActionRow(
    @StringRes title: Int,
    @StringRes summary: Int? = null,
    @DrawableRes icon: Int? = null,
    value: String? = null,
    danger: Boolean = false,
    onClick: () -> Unit,
) = LinkRow(
    stringResource(title),
    summary?.let { stringResource(it) },
    value,
    leading = icon?.let { { SettingIconBadge(it) } },
    danger,
    onClick,
)

/** [ActionRow] about something with a name and a picture of its own: an app. */
@Composable
internal fun LinkRow(
    title: String,
    summary: String? = null,
    value: String? = null,
    leading: (@Composable () -> Unit)? = null,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    SettingRow(
        title,
        Modifier.clickable(role = Role.Button, onClick = onClick),
        summary,
        leading,
        danger,
        trailing = value?.let { { SettingValue(it) } },
    )
}

/**
 * A row that comes and goes with another setting: it unfolds in its group, which closes up behind it as it
 * folds away. One row to each, for each to keep a strip of its own.
 */
@Composable
internal fun Fold(visible: Boolean, content: @Composable () -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible,
        enter = expandVertically(motion.defaultSpatialSpec(), Alignment.Top) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.defaultSpatialSpec(), Alignment.Top) + fadeOut(motion.fastEffectsSpec()),
    ) { content() }
}

private val ValueWidth = 160.dp
