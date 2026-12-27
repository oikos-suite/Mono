package com.wander.mono.ui.components.sheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.rememberMonoHaptics

/** A handful of short choices as a grid of buttons, [columns] to a row; the chosen one is round, on the accent. */
@Composable
fun SheetOptions(options: List<SheetOption>, columns: Int, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(start = SheetMargin, end = SheetMargin, bottom = 12.dp).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(OptionGap),
    ) {
        optionRows(options, columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(OptionGap)) {
                row.forEach { Option(it, Modifier.weight(it.places.toFloat())) }
                // A short last row keeps the width of the others' buttons.
                repeat(columns - row.sumOf { it.places }) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Option(option: SheetOption, modifier: Modifier) {
    val haptics = rememberMonoHaptics()
    ToggleButton(
        checked = option.chosen,
        onCheckedChange = {
            haptics.segment()
            option.onChoose()
        },
        modifier = modifier.heightIn(min = 56.dp).semantics { role = Role.RadioButton },
        shapes = ToggleButtonShapes(
            shape = RoundedCornerShape(14.dp),
            pressedShape = RoundedCornerShape(20.dp),
            checkedShape = RoundedCornerShape(28.dp),
        ),
        colors = ToggleButtonDefaults.toggleButtonColors(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(option.label, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

/** [options] in order, as many to a row as fit in [columns] places. */
internal fun optionRows(options: List<SheetOption>, columns: Int): List<List<SheetOption>> =
    options.fold(emptyList<List<SheetOption>>()) { rows, option ->
        val last = rows.lastOrNull()
        if (last != null && last.sumOf { it.places } + option.places <= columns) {
            rows.dropLast(1) + listOf(last + option)
        } else {
            rows + listOf(listOf(option))
        }
    }

private val OptionGap = 4.dp
