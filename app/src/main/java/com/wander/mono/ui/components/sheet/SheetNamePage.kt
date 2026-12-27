package com.wander.mono.ui.components.sheet

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextRange

/**
 * Names something in a sheet: a field on [name], all selected so typing replaces it, then [save].
 * [accepts] says whether what is typed can be saved; [other] is a second answer under it.
 */
@Composable
fun SheetNamePage(
    title: String,
    label: String,
    name: String,
    save: String,
    onSave: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    accepts: (String) -> Boolean = { true },
    other: SheetButton? = null,
) {
    val field = rememberTextFieldState(name, TextRange(0, name.length))
    val typed = field.text.toString()
    val done = { if (accepts(typed)) onSave(typed) }
    SheetColumn {
        SheetTitle(title, onBack = onBack)
        SheetNameField(field, label, onDone = done)
        SheetButtons(SheetButton(save, enabled = accepts(typed), onClick = done), other)
    }
}
