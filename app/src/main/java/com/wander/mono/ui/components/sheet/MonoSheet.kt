package com.wander.mono.ui.components.sheet

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import java.util.UUID

/**
 * Every bottom sheet in Mono, for as long as it is composed: it asks the [LocalSheetHost] to draw
 * [content] and to take it away again. [onDismissRequest] drops the state that composes it; the sheet
 * then slides away by itself. A [clear] one leaves what is behind it as it is, for what it changes there
 * to be seen. An action in the sheet closes it through the `dismiss` [content] receives.
 */
@Composable
fun MonoSheet(
    onDismissRequest: () -> Unit,
    clear: Boolean = false,
    content: @Composable ColumnScope.(dismiss: SheetDismiss) -> Unit,
) {
    val host = LocalSheetHost.current
    // Saved, so what its content saves finds its way back after the activity is recreated.
    val id = rememberSaveable { UUID.randomUUID().toString() }
    val entry = remember(host, id) { SheetEntry(id, clear, host) }
    val keyboard = LocalSoftwareKeyboardController.current
    DisposableEffect(entry) {
        // The keyboard of the field under it would take the room the sheet slides into.
        keyboard?.hide()
        host.show(entry)
        onDispose { host.leave(entry) }
    }
    SideEffect {
        entry.onDismiss = onDismissRequest
        entry.content = content
    }
}
