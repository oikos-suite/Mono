package com.wander.mono.ui.components.sheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.MonoLoadingIndicator

/** The answers a sheet waits for: the [main] one on the accent, and [other], if any, under it. */
@Composable
fun SheetButtons(main: SheetButton, other: SheetButton? = null) {
    Column(
        Modifier.fillMaxWidth().padding(start = SheetMargin, end = SheetMargin, top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = main.onClick,
            shapes = answerShapes(),
            enabled = main.enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            if (main.busy) MonoLoadingIndicator() else Text(main.label, style = MaterialTheme.typography.titleMedium)
        }
        if (other != null) {
            FilledTonalButton(
                onClick = other.onClick,
                shapes = answerShapes(),
                enabled = other.enabled,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(other.label, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** One answer; [busy] while what it started is not done. */
class SheetButton(
    val label: String,
    val enabled: Boolean = true,
    val busy: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
private fun answerShapes(): ButtonShapes =
    ButtonDefaults.shapes(shape = RoundedCornerShape(28.dp), pressedShape = RoundedCornerShape(16.dp))
