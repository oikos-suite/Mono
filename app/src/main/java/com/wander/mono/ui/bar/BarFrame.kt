package com.wander.mono.ui.bar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp

/**
 * How far each of the bar's changes has gone, 0 to 1. Every one is a finger's or a spring's, and they
 * overlap: a drawer pulled up while something plays moves [drawer] and [live] is still 1.
 */
internal data class BarPose(
    /** Something is live, so the bar has a part for it beside its field. */
    val live: Float,
    /** The drawer is up: the live part gives its room to the field and keeps only its picture. */
    val drawer: Float,
    /** The live part is pulled open, over the field. */
    val expanded: Float,
    /** The field takes the whole bar: searching, replying, editing. */
    val field: Float,
    /** The live part has the whole bar to itself: quiet mode, with nothing else going on. */
    val alone: Float,
)

/** Where the bar's two parts sit, in pixels: the live part from the start, the field from the end. */
internal data class BarFrame(val liveWidth: Int, val liveLift: Int, val fieldWidth: Int)

/**
 * The bar's two parts for a bar [width] wide and [height] tall with [gap] between them. At rest the
 * field is a round button at the end; with nothing live it is the whole bar. The drawer widens it to
 * all but a round live part, and an open live part rises over it, both the bar's whole width.
 */
internal fun barFrame(width: Int, height: Int, gap: Int, pose: BarPose): BarFrame {
    val button = height * (1f - pose.alone)
    val beside = lerp(button, (width - height - gap).toFloat(), pose.drawer)
    val whole = maxOf(pose.expanded, pose.field).coerceIn(0f, 1f)
    val field = lerp(width.toFloat(), lerp(beside, width.toFloat(), whole), pose.live)
    // The gap closes with the button, so a live part on its own reaches the bar's end.
    val split = gap * (beside / height).coerceAtMost(1f)
    val live = lerp(width - beside - split, width.toFloat(), pose.expanded)
    return BarFrame(
        liveWidth = live.toInt().coerceIn(0, width),
        liveLift = ((height + gap) * pose.expanded).toInt(),
        fieldWidth = field.toInt().coerceIn(0, width),
    )
}

private fun lerp(from: Float, to: Float, by: Float): Float = from + (to - from) * by

/** The live part's corners: round outside, tight towards the field, below it once open. */
internal fun liveShape(pose: BarPose): RoundedCornerShape {
    val round = BarHeight / 2
    val open = pose.expanded.coerceIn(0f, 1f)
    val end = maxOf(open, pose.alone.coerceIn(0f, 1f) * (1f - pose.drawer.coerceIn(0f, 1f)))
    val under = pose.alone.coerceIn(0f, 1f) * (1f - open)
    return RoundedCornerShape(
        topStart = round,
        topEnd = lerp(BarJoint, round, end),
        bottomEnd = lerp(BarJoint, round, under),
        bottomStart = lerp(round, BarJoint, open),
    )
}

/** The field's corners: round outside, tight towards the live part, above it once that is open. */
internal fun fieldShape(pose: BarPose): RoundedCornerShape {
    val round = BarHeight / 2
    val open = pose.expanded.coerceIn(0f, 1f)
    val own = maxOf(pose.field, 1f - pose.live).coerceIn(0f, 1f)
    return RoundedCornerShape(
        topStart = lerp(BarJoint, round, own),
        topEnd = lerp(round, BarJoint, open),
        bottomEnd = round,
        bottomStart = lerp(BarJoint, round, maxOf(own, open)),
    )
}

/** The bar's height at rest, and its round parts' width. */
val BarHeight: Dp = 64.dp

/** Between the bar's two parts, as in an Expressive connected group. */
internal val BarGap: Dp = 4.dp

/** The bar's gap above the bottom inset. */
internal val BarMargin: Dp = 6.dp

/** How much of home's and the drawer's foot the bar takes above the bottom inset, air included. */
val BarRoom: Dp = BarHeight + BarMargin + 14.dp

/** The corners where the two parts meet. */
private val BarJoint: Dp = 14.dp
