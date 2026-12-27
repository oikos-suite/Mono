package com.wander.mono.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetButton
import com.wander.mono.ui.components.sheet.SheetButtons
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetFieldShape
import com.wander.mono.ui.components.sheet.SheetMargin
import com.wander.mono.ui.components.sheet.SheetMark
import com.wander.mono.ui.components.sheet.SheetTitle
import com.wander.mono.ui.components.sheet.sheetFieldColors

/**
 * Before saving: seal the backup with a passphrase, typed twice, or save it plain. The fields are
 * never saved state: a passphrase is handed over as a character array and the fields cleared.
 */
@Composable
internal fun SealBackupSheet(onSeal: (CharArray) -> Unit, onPlain: () -> Unit, onDismiss: () -> Unit) {
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        val first = remember { TextFieldState() }
        val second = remember { TextFieldState() }
        ClearOnLeave(first, second)
        val long = first.text.length >= MIN_PASSPHRASE
        val same = first.text.toString() == second.text.toString()
        val seal = {
            if (long && same) {
                val passphrase = first.take().also { second.clearText() }
                dismiss { onSeal(passphrase) }
            }
        }
        SheetColumn {
            SheetMark(R.drawable.sym_key)
            SheetTitle(stringResource(R.string.backup_seal_title), stringResource(R.string.backup_seal_text))
            PassphraseField(
                first,
                R.string.backup_seal_passphrase,
                isError = first.text.isNotEmpty() && !long,
                supporting = pluralStringResource(R.plurals.backup_seal_short, MIN_PASSPHRASE, MIN_PASSPHRASE),
            )
            val mismatch = second.text.isNotEmpty() && !same
            PassphraseField(
                second,
                R.string.backup_seal_repeat,
                isError = mismatch,
                supporting = stringResource(R.string.backup_seal_mismatch).takeIf { mismatch },
                onDone = seal,
            )
            SheetButtons(
                SheetButton(stringResource(R.string.backup_seal_confirm), enabled = long && same, onClick = seal),
                SheetButton(stringResource(R.string.backup_seal_skip)) { dismiss(onPlain) },
            )
        }
    }
}

/** A sealed backup's passphrase. Says so when the last one was wrong; waits while one is tried. */
@Composable
internal fun OpenSealedSheet(prompt: SealedPrompt, onOpen: (CharArray) -> Unit, onDismiss: () -> Unit) {
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        val field = remember { TextFieldState() }
        ClearOnLeave(field)
        val open = { if (field.text.isNotEmpty() && !prompt.opening) onOpen(field.take()) }
        SheetColumn {
            SheetMark(R.drawable.sym_lock)
            SheetTitle(stringResource(R.string.backup_open_title), stringResource(R.string.backup_open_text))
            PassphraseField(
                field,
                R.string.backup_seal_passphrase,
                isError = prompt.wrong,
                supporting = stringResource(R.string.backup_error_passphrase).takeIf { prompt.wrong },
                enabled = !prompt.opening,
                onDone = open,
            )
            SheetButtons(
                SheetButton(
                    stringResource(R.string.backup_open_confirm),
                    enabled = field.text.isNotEmpty() && !prompt.opening,
                    busy = prompt.opening,
                    onClick = open,
                ),
                SheetButton(stringResource(R.string.backup_restore_cancel)) { dismiss() },
            )
        }
    }
}

/** Asks once more before what is on the phone is replaced. */
@Composable
internal fun RestoreSheet(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        SheetColumn {
            SheetMark(R.drawable.sym_download)
            SheetTitle(stringResource(R.string.backup_restore_title), stringResource(R.string.backup_restore_text))
            SheetButtons(
                SheetButton(stringResource(R.string.backup_restore_confirm), onClick = onConfirm),
                SheetButton(stringResource(R.string.backup_restore_cancel)) { dismiss() },
            )
        }
    }
}

/**
 * A hidden-text field with an eye to show it while typing a long passphrase. The keyboard's action
 * moves to the next field, or, given [onDone], is Done and runs it.
 */
@Composable
private fun PassphraseField(
    state: TextFieldState,
    @StringRes label: Int,
    isError: Boolean,
    supporting: String?,
    enabled: Boolean = true,
    onDone: (() -> Unit)? = null,
) {
    var shown by remember { mutableStateOf(false) }
    OutlinedSecureTextField(
        state = state,
        labelPosition = TextFieldLabelPosition.Above(),
        label = { Text(stringResource(label)) },
        isError = isError,
        enabled = enabled,
        supportingText = if (supporting != null) {
            { Text(supporting) }
        } else {
            null
        },
        textObfuscationMode = if (shown) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        trailingIcon = {
            IconButton(onClick = { shown = !shown }) {
                Icon(
                    painterResource(R.drawable.sym_visibility),
                    stringResource(if (shown) R.string.passphrase_hide else R.string.passphrase_show),
                    tint = if (shown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next,
        ),
        onKeyboardAction = onDone?.let { done -> KeyboardActionHandler { done() } },
        shape = SheetFieldShape,
        colors = sheetFieldColors(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = SheetMargin, vertical = 4.dp),
    )
}

/** The field's text as a character array for the cipher, the field then emptied. */
private fun TextFieldState.take(): CharArray {
    val chars = CharArray(text.length) { text[it] }
    clearText()
    return chars
}

/** Clears the fields when the sheet goes, however it goes. */
@Composable
private fun ClearOnLeave(vararg fields: TextFieldState) {
    DisposableEffect(Unit) { onDispose { fields.forEach { it.clearText() } } }
}

/** Short enough to type on a phone, long enough that 310,000 rounds of PBKDF2 mean something. */
private const val MIN_PASSPHRASE = 8
