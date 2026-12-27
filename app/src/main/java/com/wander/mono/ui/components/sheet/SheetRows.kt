package com.wander.mono.ui.components.sheet

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.components.CheckSwitch
import com.wander.mono.ui.components.rememberMonoHaptics

/** A plain row of a sheet: its symbol, its words, where it stands now ([value]); [danger] removes something. */
@Composable
fun SheetRow(
    @DrawableRes symbol: Int,
    label: String,
    value: String? = null,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    SheetRowFrame(
        label,
        color,
        { Icon(painterResource(symbol), null) },
        Modifier.clickable(role = Role.Button, onClick = onClick),
    ) {
        if (value != null) SheetValueText(value)
    }
}

/** A row that switches something on or off as a whole; the sheet stays, for the switch to be seen turning. */
@Composable
fun SheetSwitch(@DrawableRes symbol: Int, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val haptics = rememberMonoHaptics()
    SheetRowFrame(
        label,
        MaterialTheme.colorScheme.onSurface,
        { Icon(painterResource(symbol), null) },
        Modifier.toggleable(checked, role = Role.Switch) {
            haptics.segment()
            onChange(it)
        },
    ) {
        CheckSwitch(checked)
    }
}

/** One of a few choices in a sheet, with an optional [leading] picture; the [chosen] one is ticked, on the accent. */
@Composable
fun SheetChoice(label: String, chosen: Boolean, leading: (@Composable () -> Unit)? = null, onChoose: () -> Unit) {
    val haptics = rememberMonoHaptics()
    SheetRowFrame(
        label,
        if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        leading,
        Modifier.selectable(chosen, role = Role.RadioButton) {
            haptics.segment()
            onChoose()
        },
    ) {
        if (chosen) Icon(painterResource(R.drawable.sym_check), null)
    }
}

@Composable
private fun SheetValueText(value: String) {
    Text(
        value,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.widthIn(max = 140.dp),
    )
}

@Composable
private fun SheetRowFrame(
    label: String,
    color: Color,
    leading: (@Composable () -> Unit)?,
    touch: Modifier,
    trailing: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides color) {
        Row(
            Modifier
                .padding(horizontal = SheetMargin - RowInset)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .then(touch)
                .heightIn(min = 52.dp)
                .padding(horizontal = RowInset, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.invoke()
            Text(
                label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            trailing()
        }
    }
}

/** How far a row's touch reaches past its words, into the sheet's margin. */
private val RowInset = 12.dp
