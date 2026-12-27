package com.wander.mono.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.home.folders.FolderSheet
import com.wander.mono.ui.home.folders.FolderViewModel
import com.wander.mono.ui.quiet.QuietLengthPage
import com.wander.mono.ui.quiet.QuietViewModel
import com.wander.mono.ui.settings.SettingsCategory
import com.wander.mono.ui.sheet.AppSheet
import com.wander.mono.ui.sheet.AppSheetViewModel
import com.wander.mono.ui.sheet.BarButtonSheet
import com.wander.mono.ui.sheet.ClockSheet
import com.wander.mono.ui.sheet.HomeSheet
import com.wander.mono.ui.sheet.MusicSheet
import com.wander.mono.ui.widgets.WidgetSheets
import com.wander.mono.ui.widgets.WidgetsViewModel

/**
 * What a long press on home opens over everything: home's own options, the clock's, the player's and the
 * round button's sheets, a widget's, a folder's and an app's (drawing icons with [icons]).
 */
@Composable
fun LauncherSheets(
    launcher: LauncherViewModel,
    sheet: AppSheetViewModel,
    quiet: QuietViewModel,
    widgets: WidgetsViewModel,
    gestures: GestureViewModel,
    icons: AppIcons,
    folders: FolderViewModel = viewModel(),
) {
    val open by launcher.sheet.collectAsStateWithLifecycle()
    val app by sheet.state.collectAsStateWithLifecycle()
    val usage by sheet.usageToday.collectAsStateWithLifecycle()
    val mayLock by gestures.available.collectAsStateWithLifecycle()
    val close = { launcher.showSheet(null) }
    when (open) {
        LauncherSheet.Home -> HomeSheet(
            quiet = quiet,
            onDismiss = close,
            onEdit = { launcher.setEditing(true) },
            onAddWidget = widgets::openPicker,
            onSettings = { launcher.openSettings() },
            onLook = { launcher.openSettings(SettingsCategory.Appearance) },
            onClock = { launcher.showSheet(LauncherSheet.Clock) },
            onLockScreen = (gestures::lockScreen).takeIf { mayLock },
        )
        LauncherSheet.Clock -> ClockSheet(onDismiss = close)
        LauncherSheet.Music -> MusicSheet(onDismiss = close)
        LauncherSheet.BarButton -> BarButtonSheet(
            icons,
            onDismiss = close,
            onPickOther = {
                // From settings, it makes way for the drawer the app is picked in.
                launcher.closeSettings()
                launcher.pickApp(PickTarget.HomeButton)
            },
        )
        LauncherSheet.Quiet -> MonoSheet(onDismissRequest = close) { dismiss ->
            QuietLengthPage(onStart = { until -> dismiss { quiet.start(until) } })
        }
        null -> Unit
    }
    WidgetSheets(widgets)
    FolderSheet(folders, icons)
    app?.let { AppSheet(it, icons, usage, sheet, folders = folders) }
}
