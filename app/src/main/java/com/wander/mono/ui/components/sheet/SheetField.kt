package com.wander.mono.ui.components.sheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

/**
 * A name to type in a sheet, its [label] over it; it takes the focus and the keyboard as the sheet opens,
 * and the keyboard's Done runs [onDone].
 */
@Composable
fun SheetNameField(state: TextFieldState, label: String, onDone: () -> Unit) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focus) {
        // The field can only take focus once it is laid out, a frame after it first composes.
        withFrameNanos { }
        focus.requestFocus()
        keyboard?.show()
    }
    OutlinedTextField(
        state = state,
        modifier = Modifier.fillMaxWidth().padding(horizontal = SheetMargin).focusRequester(focus),
        textStyle = MaterialTheme.typography.bodyLarge,
        labelPosition = TextFieldLabelPosition.Above(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
        ),
        onKeyboardAction = { onDone() },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = SheetFieldShape,
        colors = sheetFieldColors(),
    )
}

/** A field on a sheet: filled, and outlined only while typed in or wrong. */
@Composable
internal fun sheetFieldColors(): TextFieldColors {
    val filled = MaterialTheme.colorScheme.surfaceContainerHighest
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = filled,
        unfocusedContainerColor = filled,
        errorContainerColor = filled,
        disabledContainerColor = filled,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
    )
}

internal val SheetFieldShape = RoundedCornerShape(18.dp)
