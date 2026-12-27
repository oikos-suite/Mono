package com.wander.mono.ui.bar

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints

/**
 * The bar's two parts where [barFrame] puts them for its [pose], read as it is laid out: a finger or
 * a spring moves them without recomposing anything. [live] is measured at its own width as the
 * smallest and the bar's as the largest, and picks its height; the bar grows up from its foot with it.
 */
@Composable
internal fun BarFrameLayout(
    pose: () -> BarPose,
    live: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    field: @Composable () -> Unit,
) {
    Layout(
        content = {
            Box { field() }
            live?.invoke()
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val now = pose()
        val width = constraints.maxWidth
        val height = BarHeight.roundToPx()
        val gap = BarGap.roundToPx()
        val frame = barFrame(width, height, gap, now)
        val fieldPart = measurables.first().measure(Constraints.fixed(frame.fieldWidth, height))
        val livePart = measurables.getOrNull(1)?.measure(
            Constraints(
                minWidth = frame.liveWidth,
                maxWidth = width,
                maxHeight = if (constraints.hasBoundedHeight) {
                    (constraints.maxHeight - height - gap).coerceAtLeast(height)
                } else {
                    Constraints.Infinity
                },
            ),
        )
        val tall = maxOf(height, (livePart?.height ?: 0) + frame.liveLift)
        layout(width, tall) {
            fieldPart.placeRelative(width - frame.fieldWidth, tall - height)
            livePart?.let { it.placeRelative(0, tall - frame.liveLift - it.height) }
        }
    }
}
