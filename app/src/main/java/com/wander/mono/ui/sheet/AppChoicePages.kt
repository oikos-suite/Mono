package com.wander.mono.ui.sheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.wander.mono.R
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.data.HomeFolder
import com.wander.mono.data.Routine
import com.wander.mono.data.SwipeAction
import com.wander.mono.data.UsageLimits
import com.wander.mono.ui.components.sheet.SheetButton
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetNamePage
import com.wander.mono.ui.components.sheet.SheetOption
import com.wander.mono.ui.components.sheet.SheetOptions
import com.wander.mono.ui.components.sheet.SheetRow
import com.wander.mono.ui.components.sheet.SheetTitle

/**
 * Names [app] on home, in the drawer and in search. A blank name, or the button offering the app's own,
 * goes back to that one ([onRename] with null).
 */
@Composable
internal fun RenamePage(app: LaunchableApp, onRename: (String?) -> Unit, onBack: () -> Unit) {
    SheetNamePage(
        title = stringResource(R.string.sheet_rename),
        label = stringResource(R.string.rename_field),
        name = app.label,
        save = stringResource(R.string.rename_save),
        onSave = onRename,
        onBack = onBack,
        other = app.systemLabel?.let { own ->
            SheetButton(stringResource(R.string.rename_reset, own)) { onRename(null) }
        },
    )
}

/** The folder a favourite goes in: one of [folders], or a new one. */
@Composable
internal fun FolderPage(
    folders: List<HomeFolder>,
    onAdd: (folderId: String) -> Unit,
    onNew: () -> Unit,
    onBack: () -> Unit,
) {
    SheetColumn {
        SheetTitle(stringResource(R.string.sheet_page_folder), stringResource(R.string.sheet_folder_about), onBack)
        folders.forEach { folder ->
            val count = pluralStringResource(R.plurals.folder_app_count, folder.apps.size, folder.apps.size)
            SheetRow(R.drawable.sym_folder, folder.name, count) { onAdd(folder.id) }
        }
        SheetRow(R.drawable.sym_create_new_folder, stringResource(R.string.sheet_new_folder), onClick = onNew)
    }
}

/** What swiping a favourite left does without opening it: a shortcut of its own, Android's page about it, nothing. */
@Composable
internal fun SwipeLeftPage(
    state: AppSheetState,
    current: SwipeAction?,
    onSet: (SwipeAction?) -> Unit,
    onBack: () -> Unit,
) {
    val actions = state.shortcuts.map { SwipeAction.Shortcut(it.id) } + listOf(SwipeAction.AppInfo, null)
    SheetColumn {
        SheetTitle(
            stringResource(R.string.sheet_page_swipe_left),
            stringResource(R.string.sheet_swipe_about, state.app.label),
            onBack,
        )
        SheetOptions(
            actions.map { action -> SheetOption(swipeName(state, action), action == current) { onSet(action) } },
            columns = 2,
        )
    }
}

/** How long a day in [app] before home sets it back; [onBack] when it is a page under another. */
@Composable
internal fun DailyLimitPage(app: LaunchableApp, current: Int?, onSet: (Int?) -> Unit, onBack: (() -> Unit)? = null) {
    SheetColumn {
        SheetTitle(
            stringResource(R.string.sheet_page_daily_limit),
            stringResource(R.string.sheet_limit_about, app.label),
            onBack,
        )
        val limits = listOf<Int?>(null) + UsageLimits.CHOICES
        SheetOptions(
            limits.map { minutes ->
                SheetOption(limitName(minutes), minutes == current, wide = minutes == null) { onSet(minutes) }
            },
            columns = 4,
        )
    }
}

/** What [action] does, in words; a shortcut the app no longer has does nothing. */
@Composable
internal fun swipeName(state: AppSheetState, action: SwipeAction?): String = when (action) {
    SwipeAction.AppInfo -> stringResource(R.string.sheet_app_info)
    is SwipeAction.Shortcut -> state.shortcuts.firstOrNull { it.id == action.id }?.label
        ?: stringResource(R.string.swipe_nothing)
    null -> stringResource(R.string.swipe_nothing)
}

/** A limit as the choices name it: No limit, 30 min, 2 h, 1 h 30 min. */
@Composable
internal fun limitName(minutes: Int?): String {
    if (minutes == null) return stringResource(R.string.limit_none)
    val hours = minutes / Routine.MINUTES_PER_HOUR
    val rest = minutes % Routine.MINUTES_PER_HOUR
    return when {
        hours == 0 -> stringResource(R.string.limit_minutes, rest)
        rest == 0 -> stringResource(R.string.limit_hours, hours)
        else -> stringResource(R.string.limit_hours_minutes, hours, rest)
    }
}
