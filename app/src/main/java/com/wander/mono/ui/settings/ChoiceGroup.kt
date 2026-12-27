package com.wander.mono.ui.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

/**
 * [count] choice buttons laid out by what fits. Every label at its full one-line width on one row:
 * a connected button group, as wide as the row, the [chosen] one taking a little more of the room left
 * than the others, easing over as the choice moves. Otherwise standalone pills on as many lines as they
 * need. [button] draws value `index` with the connected [ToggleButtonShapes] of its place, or null for a
 * standalone pill.
 *
 * The measure decides; the shapes follow it on the next frame, so a group that stops fitting
 * (a larger font, a narrower window) is laid out right at once and reshaped a frame later. The
 * decision reaches composition only once placed: state written during measure would recompose the
 * buttons mid-layout, and inside a lazy list that places nodes the layout no longer tracks.
 */
@Composable
internal fun ChoiceGroup(
    count: Int,
    chosen: Int,
    modifier: Modifier = Modifier,
    button: @Composable (index: Int, shapes: ToggleButtonShapes?) -> Unit,
) {
    var wrapped by remember { mutableStateOf(false) }
    // Plain, not snapshot state: measure may write it, composition only sees it through [wrapped].
    val decided = remember { booleanArrayOf(false) }
    val leading = ButtonGroupDefaults.connectedLeadingButtonShapes()
    val middle = ButtonGroupDefaults.connectedMiddleButtonShapes()
    val trailing = ButtonGroupDefaults.connectedTrailingButtonShapes()
    val grow = List(count) { index ->
        animateFloatAsState(
            if (index == chosen) CHOSEN_GROWTH else 1f,
            MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "choice",
        )
    }
    Layout(
        content = {
            repeat(count) { index ->
                val shapes = when {
                    wrapped -> null
                    index == 0 -> leading
                    index == count - 1 -> trailing
                    else -> middle
                }
                button(index, shapes)
            }
        },
        modifier = modifier.onPlaced { if (wrapped != decided[0]) wrapped = decided[0] },
    ) { measurables, constraints ->
        val tight = ButtonGroupDefaults.ConnectedSpaceBetween.roundToPx()
        val natural = measurables.map { it.maxIntrinsicWidth(Constraints.Infinity) }
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else natural.sum() + tight * (count - 1)
        val widths = rowWidths(natural, grow.map { it.value }, width, tight)
        decided[0] = widths == null
        if (widths != null) connectedRow(measurables, widths, width, tight, constraints) else pills(measurables, width)
    }
}

/**
 * Each button's width when all [natural] widths share one [width] row with [gap] between: its own plus
 * its part of what is left, in proportion to how much it [grow]s; null when they do not fit at all.
 */
internal fun rowWidths(natural: List<Int>, grow: List<Float>, width: Int, gap: Int): List<Int>? {
    val left = width - gap * (natural.size - 1) - natural.sum()
    if (natural.isEmpty() || left < 0) return if (natural.isEmpty()) emptyList() else null
    val shares = grow.map { (left * it / grow.sum()).toInt() }
    // The pixels lost to rounding go to the last one, for the row to end on its edge.
    return natural.mapIndexed { i, own -> own + shares[i] + if (i == natural.lastIndex) left - shares.sum() else 0 }
}

private fun MeasureScope.connectedRow(
    measurables: List<Measurable>,
    widths: List<Int>,
    width: Int,
    gap: Int,
    constraints: Constraints,
): MeasureResult {
    val placeables = measurables.mapIndexed { i, m ->
        m.measure(Constraints(widths[i], widths[i], 0, constraints.maxHeight))
    }
    val height = placeables.maxOfOrNull { it.height } ?: 0
    return layout(width, height) {
        var x = 0
        placeables.forEach { p ->
            p.placeRelative(x, (height - p.height) / 2)
            x += p.width + gap
        }
    }
}

/** Standalone pills, each at its own width, filling line after line from the start edge. */
private fun MeasureScope.pills(measurables: List<Measurable>, width: Int): MeasureResult {
    val gap = PillGap.roundToPx()
    val placeables = measurables.map { it.measure(Constraints(maxWidth = width)) }
    val lines = mutableListOf<MutableList<Int>>()
    var used = 0
    placeables.forEachIndexed { i, p ->
        val line = lines.lastOrNull()
        if (line == null || used + gap + p.width > width) {
            lines += mutableListOf(i)
            used = p.width
        } else {
            line += i
            used += gap + p.width
        }
    }
    val heights = lines.map { line -> line.maxOf { placeables[it].height } }
    val height = heights.sum() + gap * (lines.size - 1).coerceAtLeast(0)
    return layout(width, height) {
        var y = 0
        lines.forEachIndexed { row, line ->
            var x = 0
            line.forEach { i ->
                val p = placeables[i]
                p.placeRelative(x, y + (heights[row] - p.height) / 2)
                x += p.width + gap
            }
            y += heights[row] + gap
        }
    }
}

/** The space between standalone pills, across and down. */
private val PillGap = 8.dp

/** How much more of the room left the chosen button takes than another. */
private const val CHOSEN_GROWTH = 1.6f
