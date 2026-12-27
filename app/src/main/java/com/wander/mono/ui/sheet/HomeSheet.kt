package com.wander.mono.ui.sheet

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wander.mono.R
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetPager
import com.wander.mono.ui.components.sheet.SheetRow
import com.wander.mono.ui.components.sheet.SheetTile
import com.wander.mono.ui.components.sheet.SheetTiles
import com.wander.mono.ui.components.sheet.rememberSheetPages
import com.wander.mono.ui.quiet.QuietLengthPage
import com.wander.mono.ui.quiet.QuietViewModel

private enum class HomePage { Options, Quiet }

/**
 * Long-press options for home itself, as opposed to one app's: editing it, adding a widget, quiet mode
 * and settings as tiles, then the shortcuts to how it looks. Turning quiet mode on asks for how long, on a
 * page of its own; it is off again at once. [onLockScreen] is null while Mono may not lock the screen.
 */
@Composable
fun HomeSheet(
    quiet: QuietViewModel,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onAddWidget: () -> Unit,
    onSettings: () -> Unit,
    onLook: () -> Unit,
    onClock: () -> Unit,
    onLockScreen: (() -> Unit)?,
) {
    val quietOn by quiet.enabled.collectAsStateWithLifecycle()
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        val pages = rememberSheetPages(HomePage.Options)
        SheetPager(pages) { page ->
            if (page == HomePage.Quiet) {
                QuietLengthPage(onStart = { until -> dismiss { quiet.start(until) } }, onBack = pages::back)
                return@SheetPager
            }
            SheetColumn {
                SheetTiles(
                    listOf(
                        homeTile(R.drawable.sym_edit, R.string.home_sheet_short_edit, R.string.home_sheet_edit, true) {
                            dismiss(onEdit)
                        },
                        homeTile(
                            R.drawable.sym_widgets,
                            R.string.home_sheet_short_widget,
                            R.string.home_sheet_add_widget,
                        ) { dismiss(onAddWidget) },
                        homeTile(
                            R.drawable.sym_quiet,
                            if (quietOn) R.string.home_sheet_short_quiet_off else R.string.home_sheet_short_quiet,
                            if (quietOn) R.string.home_sheet_quiet_off else R.string.home_sheet_quiet_on,
                        ) { if (quietOn) dismiss { quiet.setEnabled(false) } else pages.open(HomePage.Quiet) },
                        homeTile(
                            R.drawable.sym_settings,
                            R.string.home_sheet_short_settings,
                            R.string.home_sheet_settings,
                        ) { dismiss(onSettings) },
                    ),
                )
                SheetRow(R.drawable.sym_palette, stringResource(R.string.home_sheet_look)) { dismiss(onLook) }
                SheetRow(R.drawable.sym_schedule, stringResource(R.string.settings_clock)) { dismiss(onClock) }
                if (onLockScreen != null) {
                    SheetRow(R.drawable.sym_lock, stringResource(R.string.home_sheet_lock)) { dismiss(onLockScreen) }
                }
            }
        }
    }
}

@Composable
private fun homeTile(
    @DrawableRes symbol: Int,
    @StringRes label: Int,
    @StringRes spoken: Int,
    main: Boolean = false,
    onClick: () -> Unit,
) = SheetTile(symbol, stringResource(label), stringResource(spoken), main, onClick)
