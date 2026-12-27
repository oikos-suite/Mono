package com.wander.mono.ui.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.ui.bar.BarViewModel
import com.wander.mono.ui.bar.media.outputName
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetRow
import com.wander.mono.ui.components.sheet.SheetTitle
import com.wander.mono.ui.settings.MediaRows
import com.wander.mono.ui.settings.SettingsViewModel

/**
 * The player's sheet, from a long press on it on the bar: whether it shows, how it opens, whether a swipe
 * skips and how long it stays once paused, the player over the sheet following each change; then where
 * the music is heard and the app it comes from.
 */
@Composable
fun MusicSheet(
    onDismiss: () -> Unit,
    settings: SettingsViewModel = viewModel(),
    bar: BarViewModel = viewModel(),
) {
    val player by bar.player.collectAsStateWithLifecycle()
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        SheetColumn {
            SheetTitle(stringResource(R.string.settings_media))
            SheetSettings { MediaRows(settings) }
            player?.media?.output?.let { output ->
                SheetRow(R.drawable.sym_speaker, stringResource(R.string.media_change_output), outputName(output)) {
                    dismiss(bar::openOutputSwitcher)
                }
            }
            player?.app?.let { app ->
                SheetRow(R.drawable.sym_music_note, stringResource(R.string.media_open_named, app.label)) {
                    dismiss(bar::openPlayer)
                }
            }
        }
    }
}
