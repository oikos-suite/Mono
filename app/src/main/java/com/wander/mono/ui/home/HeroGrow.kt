package com.wander.mono.ui.home

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.util.lerp
import kotlin.math.roundToInt

/**
 * The clock grown by the hero pull at [progress]: drawn scaled from its top edge (its start, or its
 * middle when [centred]) and taking the grown height in the layout, so what is under it moves down
 * with it instead of being covered. A clock wider than its room at rest (a big face on a narrow
 * phone, an AM or PM) is drawn as large as fits rather than cut off. Read at layout time: a pull
 * relayouts the header only.
 */
internal fun Modifier.heroGrow(progress: () -> Float, centred: Boolean): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
    val room = if (constraints.hasBoundedWidth && placeable.width > 0) {
        constraints.maxWidth / placeable.width.toFloat()
    } else {
        1f
    }
    val scale = heroScale(progress(), room)
    // At rest it takes the width it is drawn at; grown, it stays put and draws past it.
    val width = (placeable.width * room.coerceAtMost(1f)).roundToInt()
    layout(width, (placeable.height * scale).roundToInt().coerceAtLeast(0)) {
        placeable.placeWithLayer(if (centred) (width - placeable.width) / 2 else 0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(if (centred) MIDDLE else 0f, 0f)
        }
    }
}

/**
 * How far the hero has grown for [pulled] px of a pull over [distance]: quick off the mark and
 * easing in to full, so a gentle pull already shows something and the end feels like a stop.
 */
internal fun heroProgress(pulled: Float, distance: Float): Float {
    if (distance <= 0f) return 0f
    val t = (pulled / distance).coerceIn(0f, 1f)
    return 1f - (1f - t) * (1f - t)
}

/**
 * The clock's scale at [progress]: up to [HERO_MAX_SCALE], but never wider than the [room] it has
 * (the available width over its own), at rest included; a settling bounce below 0 dips it just under
 * its size.
 */
internal fun heroScale(progress: Float, room: Float): Float =
    lerp(room.coerceAtMost(1f), room.coerceAtMost(HERO_MAX_SCALE), progress)

/** The display size the hero grows the clock toward, as a share of its own. */
internal const val HERO_MAX_SCALE = 1.25f

/** Halfway across, as a transform origin's fraction of the width. */
private const val MIDDLE = 0.5f
