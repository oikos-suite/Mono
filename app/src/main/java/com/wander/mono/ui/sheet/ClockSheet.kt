package com.wander.mono.ui.sheet

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.ui.components.SegmentedColumn
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetTitle
import com.wander.mono.ui.settings.ClockRows
import com.wander.mono.ui.settings.SettingsViewModel

/**
 * The clock's own sheet, from a long press on it: the same rows as in settings (font, weight, size,
 * style, alignment, date), under home's own clock, which nothing dims and which follows each change.
 */
@Composable
fun ClockSheet(onDismiss: () -> Unit, settings: SettingsViewModel = viewModel()) {
    val window = LocalWindowInfo.current.containerSize.height
    val room = with(LocalDensity.current) { (window * SHEET_SHARE).toDp() }
    MonoSheet(onDismissRequest = onDismiss, clear = true) {
        SheetColumn(Modifier.heightIn(max = room)) {
            SheetTitle(stringResource(R.string.settings_clock))
            SheetSettings { ClockRows(settings) }
        }
    }
}

/** Setting rows on a sheet, as their one segmented card, a step above it. */
@Composable
internal fun SheetSettings(content: @Composable () -> Unit) {
    SegmentedColumn(
        Modifier.padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 12.dp),
        MaterialTheme.colorScheme.surfaceContainerHigh,
        content,
    )
}

/** The part of the window the rows may take, so the clock over them stays in sight. */
private const val SHEET_SHARE = 0.55f
