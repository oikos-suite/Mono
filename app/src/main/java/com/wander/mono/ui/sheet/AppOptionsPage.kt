package com.wander.mono.ui.sheet

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.core.apps.AppKey
import com.wander.mono.data.HomeFolder
import com.wander.mono.data.settings.IconMode
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.rememberCredentialPrompt
import com.wander.mono.ui.components.sheet.ArrivingIcon
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetDismiss
import com.wander.mono.ui.components.sheet.SheetHeader
import com.wander.mono.ui.components.sheet.SheetRow
import com.wander.mono.ui.components.sheet.SheetSwitch
import com.wander.mono.ui.components.sheet.SheetTile
import com.wander.mono.ui.components.sheet.SheetTiles
import com.wander.mono.ui.home.FocusViewModel
import com.wander.mono.ui.home.folders.FolderViewModel

/**
 * The app sheet's first page: the app's icon, name (a small lock after it while locked) and today's use;
 * the few things it is mostly opened for as tiles ([appTiles]) and the app's shortcuts as chips; then the
 * rest as plain rows, what is on or off with a switch, removing it last.
 */
@Composable
internal fun AppOptionsPage(
    state: AppSheetState,
    shape: AppSheetStructure?,
    icons: AppIcons,
    usageToday: SheetUsage,
    sheet: AppSheetViewModel,
    structure: AppSheetStructureViewModel,
    folders: FolderViewModel,
    open: (AppSheetPage) -> Unit,
    dismiss: SheetDismiss,
) {
    val key = state.app.key
    SheetColumn {
        SheetHeader(
            title = state.app.label,
            leading = if (icons.mode == IconMode.TextOnly) {
                null
            } else {
                { ArrivingIcon(key) { AppIcon(key, icons, size = 56.dp) } }
            },
            supporting = if (usageToday == SheetUsage.Hidden) null else ({ UsageLine(usageToday) }),
            badge = { LockBadge(state.isLocked) },
        )
        SheetTiles(appTiles(state, shape?.folder, sheet, folders, open, dismiss))
        if (state.shortcuts.isNotEmpty()) {
            ShortcutRow(
                app = key,
                shortcuts = state.shortcuts,
                icons = icons,
                loadIcon = sheet::shortcutIcon,
                onShortcut = { shortcut -> dismiss { sheet.launchShortcut(shortcut) } },
                modifier = Modifier.padding(bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 24.dp),
            )
        }
        SheetRow(R.drawable.sym_edit, stringResource(R.string.sheet_rename)) { open(AppSheetPage.Rename) }
        if (state.isFavorite && shape != null) HomeRows(state, shape, sheet, structure, open)
        LockSwitch(state, sheet)
        if (state.isFavorite) FocusRow(key, dismiss)
        // Hiding a favourite is a row: its tile puts it in a folder. So is showing a hidden one again.
        if (state.isFavorite || !state.canGoOnHome) HideRow(state, sheet, dismiss)
        SheetRow(R.drawable.sym_delete, stringResource(R.string.sheet_uninstall), danger = true) {
            dismiss { sheet.uninstall(key) }
        }
    }
}

/** Open first, on the accent; then its place: on home or not, in a folder, out of the drawer; then Android's page. */
@Composable
private fun appTiles(
    state: AppSheetState,
    folder: HomeFolder?,
    sheet: AppSheetViewModel,
    folders: FolderViewModel,
    open: (AppSheetPage) -> Unit,
    dismiss: SheetDismiss,
): List<SheetTile> {
    val key = state.app.key
    val openTile = SheetTile(R.drawable.sym_arrow_forward, stringResource(R.string.action_open), main = true) {
        dismiss { sheet.open(key) }
    }
    val homeTile = tile(R.drawable.sym_add, R.string.sheet_short_add_home, R.string.sheet_add_to_home) {
        dismiss { sheet.addToHome(key) }
    }.takeIf { !state.isFavorite && state.canGoOnHome }
        ?: tile(R.drawable.sym_remove, R.string.sheet_short_remove_home, R.string.sheet_remove_from_home) {
            dismiss { sheet.removeFromHome(key) }
        }.takeIf { state.isFavorite }
    val placeTile = when {
        folder != null -> SheetTile(
            R.drawable.sym_folder_off,
            stringResource(R.string.sheet_short_take_out),
            stringResource(R.string.sheet_take_out_of_folder, folder.name),
        ) { dismiss { folders.takeOut(key) } }
        state.isFavorite -> tile(R.drawable.sym_folder, R.string.sheet_short_folder, R.string.sheet_page_folder) {
            open(AppSheetPage.Folder)
        }
        !state.canGoOnHome -> null
        state.isHidden -> tile(R.drawable.sym_visibility, R.string.sheet_short_unhide, R.string.sheet_unhide) {
            dismiss { sheet.setHidden(key, false) }
        }
        else -> tile(R.drawable.sym_visibility_off, R.string.sheet_short_hide, R.string.sheet_hide) {
            dismiss { sheet.setHidden(key, true) }
        }
    }
    val infoTile = tile(R.drawable.sym_info, R.string.sheet_short_app_info, R.string.sheet_app_info) {
        dismiss { sheet.openAppInfo(key) }
    }
    return listOfNotNull(openTile, homeTile, placeTile, infoTile)
}

@Composable
private fun tile(@DrawableRes symbol: Int, @StringRes label: Int, @StringRes spoken: Int, onClick: () -> Unit) =
    SheetTile(symbol, stringResource(label), stringResource(spoken), onClick = onClick)

/** What only a favourite has: its swipe left, its daily limit while the nudge is on, and two switches. */
@Composable
private fun HomeRows(
    state: AppSheetState,
    shape: AppSheetStructure,
    sheet: AppSheetViewModel,
    structure: AppSheetStructureViewModel,
    open: (AppSheetPage) -> Unit,
) {
    val key = state.app.key
    SheetRow(R.drawable.sym_swipe, stringResource(R.string.sheet_page_swipe_left), swipeName(state, shape.swipe)) {
        open(AppSheetPage.SwipeLeft)
    }
    // Android tells the time spent in apps of Mono's own profile only.
    if (shape.limitsOffered && state.app.isMainProfile) {
        SheetRow(
            R.drawable.sym_hourglass_bottom,
            stringResource(R.string.sheet_page_daily_limit),
            limitName(shape.dailyLimit),
        ) { open(AppSheetPage.DailyLimit) }
    }
    SheetSwitch(R.drawable.sym_notifications_off, stringResource(R.string.sheet_mute_on_home), shape.muted) {
        structure.setMuted(key, it)
    }
    state.liftsWithHeadphones?.let { lifts ->
        SheetSwitch(R.drawable.sym_headphones, stringResource(R.string.sheet_headphones_top), lifts) {
            sheet.setLiftsWithHeadphones(key, it)
        }
    }
}

/** Locks the app at once; anyone holding the phone could lift the lock again, so that asks for the screen lock. */
@Composable
private fun LockSwitch(state: AppSheetState, sheet: AppSheetViewModel) {
    val key = state.app.key
    val unlockForGood = rememberCredentialPrompt(
        R.string.app_lock_remove_title,
        onSuccess = { sheet.setLocked(key, false) },
        // Without a screen lock the lock guards nothing, and would keep the app shut for good.
        onNoScreenLock = { sheet.setLocked(key, false) },
    )
    SheetSwitch(R.drawable.sym_lock, stringResource(R.string.sheet_lock), state.isLocked) { lock ->
        if (lock) sheet.setLocked(key, true) else unlockForGood()
    }
}

/** An hour of home with nothing but this app in sight, or the end of it. */
@Composable
private fun FocusRow(key: AppKey, dismiss: SheetDismiss, focus: FocusViewModel = viewModel()) {
    val focused by focus.focused.collectAsStateWithLifecycle()
    val label = if (focused == key) R.string.focus_end else R.string.sheet_focus_hour
    SheetRow(R.drawable.sym_center_focus_strong, stringResource(label)) {
        dismiss { if (focused == key) focus.end() else focus.focusForAnHour(key) }
    }
}

@Composable
private fun HideRow(state: AppSheetState, sheet: AppSheetViewModel, dismiss: SheetDismiss) {
    val hidden = state.isHidden
    SheetRow(
        if (hidden) R.drawable.sym_visibility else R.drawable.sym_visibility_off,
        stringResource(if (hidden) R.string.sheet_unhide else R.string.sheet_hide),
    ) { dismiss { sheet.setHidden(state.app.key, !hidden) } }
}
