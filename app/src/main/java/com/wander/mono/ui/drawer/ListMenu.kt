package com.wander.mono.ui.drawer

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.data.settings.DrawerSort

/**
 * The drawer list's options, at the end of the bar's field so the list itself stays bare as Niagara's:
 * whose apps (all, personal, work; only with a work profile), the category chips, newest-first order,
 * then the two ways out of the list: the private space ([onPrivate], left out without one, when
 * [privateLocked] is null) and Mono's own settings ([onSettings]). The menu grows out of its button; each
 * choice applies at once and closes it.
 * What is on stands in the accent.
 */
@Composable
internal fun ListOptions(
    controls: ListControls,
    actions: DrawerListActions,
    privateLocked: Boolean?,
    onPrivate: () -> Unit,
    onSettings: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val title = stringResource(R.string.drawer_list_options)
    val choose = { action: () -> Unit ->
        open = false
        action()
    }
    Box {
        IconButton({ open = true }) { Icon(painterResource(R.drawable.sym_tune), title) }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.semantics { paneTitle = title },
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            ListChoiceItems(controls, actions, choose)
            HorizontalDivider()
            if (privateLocked != null) {
                val symbol = if (privateLocked) R.drawable.sym_lock else R.drawable.sym_lock_open
                MenuLink(symbol, R.string.drawer_rail_private) { choose(onPrivate) }
            }
            MenuLink(R.drawable.sym_settings, R.string.settings_title) { choose(onSettings) }
        }
    }
}

/** What the list shows and in which order; [choose] closes the menu around each choice. */
@Composable
private fun ListChoiceItems(controls: ListControls, actions: DrawerListActions, choose: (() -> Unit) -> Unit) {
    val choices = controls.choices
    if (controls.hasWork) {
        ProfileFilter.entries.forEach { filter ->
            val chosen = choices.profile == filter
            MenuChoice(profileSymbol(filter), profileLabel(filter), checked = chosen, radio = true) {
                choose { actions.onProfile(filter) }
            }
        }
        HorizontalDivider()
    }
    MenuChoice(R.drawable.sym_interests, R.string.drawer_show_categories, checked = choices.showCategories) {
        choose(actions.onToggleCategories)
    }
    val recent = choices.sort == DrawerSort.Recent
    MenuChoice(R.drawable.sym_schedule, R.string.drawer_sort_by_recent, checked = recent) {
        choose { actions.onSort(if (recent) DrawerSort.Alphabetical else DrawerSort.Recent) }
    }
}

/** A way out of the list: its glyph and its words. */
@Composable
private fun MenuLink(@DrawableRes symbol: Int, @StringRes label: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { MenuWords(label) },
        onClick = onClick,
        leadingIcon = { Icon(painterResource(symbol), contentDescription = null) },
        contentPadding = MENU_PADDING,
    )
}

@Composable
private fun MenuWords(@StringRes label: Int) {
    Text(stringResource(label), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
}

/** One option: its glyph, its words, and a check while it is on; a radio choice among its peers when [radio]. */
@Composable
private fun MenuChoice(
    @DrawableRes symbol: Int,
    @StringRes label: Int,
    checked: Boolean,
    radio: Boolean = false,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { MenuWords(label) },
        onClick = onClick,
        leadingIcon = { Icon(painterResource(symbol), contentDescription = null) },
        colors = if (checked) accented() else MenuDefaults.itemColors(),
        contentPadding = MENU_PADDING,
        trailingIcon = if (checked) {
            { Icon(painterResource(R.drawable.sym_check), contentDescription = null) }
        } else {
            null
        },
        modifier = Modifier.semantics {
            selected = checked
            role = if (radio) Role.RadioButton else Role.Checkbox
        },
    )
}

@Composable
private fun accented(): MenuItemColors {
    val accent = MaterialTheme.colorScheme.primary
    return MenuDefaults.itemColors(textColor = accent, leadingIconColor = accent, trailingIconColor = accent)
}

@DrawableRes
private fun profileSymbol(filter: ProfileFilter): Int = when (filter) {
    ProfileFilter.All -> R.drawable.sym_apps
    ProfileFilter.Personal -> R.drawable.sym_person
    ProfileFilter.Work -> R.drawable.sym_work
}

@StringRes
private fun profileLabel(filter: ProfileFilter): Int = when (filter) {
    ProfileFilter.All -> R.string.drawer_profile_all
    ProfileFilter.Personal -> R.string.drawer_profile_personal
    ProfileFilter.Work -> R.string.drawer_profile_work
}

private val MENU_PADDING = PaddingValues(horizontal = 20.dp)
