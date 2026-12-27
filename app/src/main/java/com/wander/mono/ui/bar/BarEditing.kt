package com.wander.mono.ui.bar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.theme.isLargeFontScale

/** What edit mode's tools do. */
class BarEditing(val onAddApp: () -> Unit, val onAddWidget: () -> Unit, val onDone: () -> Unit)

/** The bar as edit mode's tools: add an app, add a widget, and Done under the thumb. */
@Composable
internal fun EditContent(editing: BarEditing) {
    val title = stringResource(R.string.state_editing)
    Row(
        Modifier.fillMaxSize().padding(horizontal = 8.dp).semantics { paneTitle = title },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tool(R.drawable.sym_add, stringResource(R.string.bar_add_app), editing.onAddApp)
        Tool(R.drawable.sym_widgets, stringResource(R.string.bar_add_widget), editing.onAddWidget)
        Spacer(Modifier.weight(1f))
        Button(
            editing.onDone,
            modifier = Modifier.heightIn(min = TOOL_HEIGHT),
            shapes = ButtonDefaults.shapes(),
        ) { Text(stringResource(R.string.edit_done)) }
    }
}

/** A symbol and its word; the word goes where large text leaves no room for it, still read out. */
@Composable
private fun Tool(@DrawableRes symbol: Int, label: String, onClick: () -> Unit) {
    val worded = !isLargeFontScale()
    TextButton(
        onClick,
        Modifier.heightIn(min = TOOL_HEIGHT),
        contentPadding = PaddingValues(horizontal = 12.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current),
    ) {
        Icon(painterResource(symbol), contentDescription = label.takeUnless { worded })
        if (worded) Text(label, Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge)
    }
}

private val TOOL_HEIGHT = 48.dp
