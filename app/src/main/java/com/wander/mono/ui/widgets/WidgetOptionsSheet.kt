package com.wander.mono.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.widgets.WidgetSize
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetHeader
import com.wander.mono.ui.components.sheet.SheetOption
import com.wander.mono.ui.components.sheet.SheetOptions
import com.wander.mono.ui.components.sheet.SheetRow

/**
 * Long-press options for a widget row: its height, home resizing it as it is chosen, then its own settings
 * when it has them, its place and removal.
 */
@Composable
fun WidgetOptionsSheet(
    state: WidgetOptionsState,
    onDismiss: () -> Unit,
    onResize: (WidgetSize) -> Unit,
    onReconfigure: () -> Unit,
    onMove: (Int) -> Unit,
    onRemove: () -> Unit,
) {
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        SheetColumn {
            SheetHeader(state.widget.label, leading = { WidgetMark() })
            SheetOptions(
                WidgetSize.entries.map { size ->
                    SheetOption(stringResource(size.label), size == state.size) { onResize(size) }
                },
                columns = WidgetSize.entries.size,
            )
            if (state.widget.canReconfigure) {
                SheetRow(R.drawable.sym_tune, stringResource(R.string.widget_reconfigure)) { dismiss(onReconfigure) }
            }
            if (state.canMoveUp) {
                SheetRow(R.drawable.sym_arrow_upward, stringResource(R.string.sheet_move_up)) { onMove(-1) }
            }
            if (state.canMoveDown) {
                SheetRow(R.drawable.sym_arrow_downward, stringResource(R.string.sheet_move_down)) { onMove(1) }
            }
            SheetRow(R.drawable.sym_delete, stringResource(R.string.widget_remove), danger = true) {
                dismiss(onRemove)
            }
        }
    }
}

@Composable
private fun WidgetMark() {
    Box(
        Modifier.size(56.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.sym_widgets), null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}
