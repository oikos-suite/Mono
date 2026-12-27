package com.wander.mono.ui.edit

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.MonoHaptics
import com.wander.mono.ui.components.rememberMonoHaptics
import com.wander.mono.ui.components.rubberBand
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The side a favourite is swiped to. */
internal enum class SwipeSide { Left, Right }

/** The distances of a favourite's swipe, in px. */
internal class RowSwipeMeasures(
    /** Let go past this and the swipe counts. */
    val distance: Float,
    /** A flick this fast (px/s) counts sooner, past [flickDistance]. */
    val flick: Float,
    val flickDistance: Float,
    /** The furthest the row gives on a side that leads somewhere, and on one that does not. */
    val give: Float,
    val refuse: Float,
)

/**
 * What letting go means after [dragged] px at [velocity] px/s: the side it was pulled to, past the
 * distance or flicked on; null when it was brought or flicked back.
 */
internal fun swipeSideFor(dragged: Float, velocity: Float, measures: RowSwipeMeasures): SwipeSide? {
    val flickedBack = abs(velocity) >= measures.flick && velocity * dragged < 0f
    val flickedOn = velocity * dragged > 0f && abs(velocity) >= measures.flick && abs(dragged) >= measures.flickDistance
    return when {
        flickedBack || abs(dragged) < measures.distance && !flickedOn -> null
        dragged < 0f -> SwipeSide.Left
        else -> SwipeSide.Right
    }
}

/**
 * A favourite following the finger sideways: it gives freely to a side that leads somewhere, ticks once
 * letting go would do it, and springs back either way. The other side gives only a little and refuses
 * with a haptic. [offset] is how far to draw the row from its place, negative to the left.
 */
@Stable
internal class RowSwipe(
    private val scope: CoroutineScope,
    private val haptics: MonoHaptics,
    private val measures: RowSwipeMeasures,
    private val settleSpec: FiniteAnimationSpec<Float>,
) {
    var offset by mutableFloatStateOf(0f)
        private set

    /** How much of what a swipe left does shows behind the row, 0 to 1. */
    val hint: Float get() = (-offset / measures.distance).coerceIn(0f, 1f)

    private var dragged = 0f
    private var armed = false
    private var settle: Job? = null

    /** The finger moved [dx] px; [sides] are the ones that lead somewhere. */
    fun dragBy(dx: Float, sides: Set<SwipeSide>) {
        settle?.cancel()
        dragged += dx
        val open = (if (dragged < 0f) SwipeSide.Left else SwipeSide.Right) in sides
        offset = rubberBand(dragged, if (open) measures.give else measures.refuse)
        val past = open && abs(dragged) >= measures.distance
        if (past && !armed) haptics.threshold()
        armed = past
    }

    /** The finger lifted at [velocity] px/s: the row goes back to its place; returns the side to run, if any. */
    fun release(velocity: Float, sides: Set<SwipeSide>): SwipeSide? {
        val side = swipeSideFor(dragged, velocity, measures)
        val runs = side?.takeIf { it in sides }
        when {
            side != null && runs == null -> haptics.reject()
            // Flicked before the distance that ticks: it is felt now.
            runs != null && !armed -> haptics.threshold()
        }
        dragged = 0f
        armed = false
        settle = scope.launch {
            animate(offset, 0f, animationSpec = settleSpec) { value, _ -> offset = value }
        }
        return runs
    }
}

@Composable
internal fun rememberRowSwipe(): RowSwipe {
    val scope = rememberCoroutineScope()
    val haptics = rememberMonoHaptics()
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val density = LocalDensity.current
    return remember(scope, haptics, spec, density) {
        val measures = with(density) {
            RowSwipeMeasures(72.dp.toPx(), 600.dp.toPx(), 24.dp.toPx(), give = 260.dp.toPx(), refuse = 20.dp.toPx())
        }
        RowSwipe(scope, haptics, measures, spec)
    }
}
