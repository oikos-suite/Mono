package com.wander.mono.ui.components

import androidx.activity.BackEventCompat
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp

/**
 * A surface as large as its window that comes out of what opened it and goes back into it: as [shown] goes
 * 0 to 1 its edges run from the bounds of that ([origin], in the surface's own coordinates; its middle when
 * unknown), rounded by [corner], to its own. A back swipe ([back], 0 to 1) makes it a card that leans the
 * way it is pulled ([lean], from [backLean]); let go past the point of no return, it leaves from there.
 */
fun Modifier.growsFrom(
    origin: () -> Rect?,
    corner: Dp,
    shown: () -> Float,
    back: () -> Float,
    lean: () -> Float,
): Modifier = graphicsLayer {
    val grown = shown().coerceIn(0f, 1f)
    // Handed back as it leaves, for it to end on its origin wherever the swipe took it.
    val given = backResistance(back()) * grown
    val scale = lerp(1f, BACK_SCALE, given)
    scaleX = scale
    scaleY = scale
    translationX = lean() * given * BACK_SHIFT.toPx()
    // Opaque for most of the way: it is seen to grow, not to fade in.
    alpha = (grown * OPAQUE_FROM).coerceAtMost(1f)
    if (grown < 1f || given > 0f) {
        shape = RoundedWindow(
            grownBounds(origin(), size, grown),
            lerp(corner.toPx(), 0f, grown) + BACK_CORNER.toPx() * given,
        )
        clip = true
    } else {
        shape = RectangleShape
        clip = false
    }
}

/**
 * What a surface that [growsFrom] its [origin] shows: it follows the surface's top edge part of the way and
 * comes in once there is room for it, rather than lying there cut off by the edges.
 */
fun Modifier.growingContent(origin: () -> Rect?, shown: () -> Float): Modifier = graphicsLayer {
    val grown = shown().coerceIn(0f, 1f)
    val top = origin()?.top ?: 0f
    translationY = (1f - grown) * (top - CONTENT_TOP.toPx()).coerceAtLeast(0f) * CONTENT_FOLLOWS
    alpha = (grown * CONTENT_FADE - CONTENT_LATE).coerceIn(0f, 1f)
}

/**
 * Which way a back swipe from [swipeEdge] pulls a surface: toward the middle, so away from the
 * left edge is right (1), away from the right edge is left (-1); a swipe from no edge does not lean.
 */
fun backLean(swipeEdge: Int): Float = when (swipeEdge) {
    BackEventCompat.EDGE_LEFT -> 1f
    BackEventCompat.EDGE_RIGHT -> -1f
    else -> 0f
}

/**
 * The part of a surface of [size] that shows once it is [grown] that far out of [origin]; when that is not
 * known, out of a flat window across its middle.
 */
internal fun grownBounds(origin: Rect?, size: Size, grown: Float): Rect {
    val middle = Rect(Offset.Zero, size).run {
        Rect(width * MIDDLE_SIDE, height * MIDDLE_TOP, width * (1f - MIDDLE_SIDE), height * (1f - MIDDLE_TOP))
    }
    return lerp(origin ?: middle, Rect(Offset.Zero, size), grown)
}

/** A rounded window of [bounds] on what it clips; one simple outline, which the renderer clips to cheaply. */
private class RoundedWindow(private val bounds: Rect, private val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rounded(RoundRect(bounds, CornerRadius(radius.coerceAtLeast(0f))))
}

/** How small a surface gets under a whole back swipe, how far it shifts and how round it gets. */
private const val BACK_SCALE = 0.9f
private val BACK_SHIFT = 20.dp
private val BACK_CORNER = 44.dp

private const val OPAQUE_FROM = 5f

private val CONTENT_TOP = 60.dp
private const val CONTENT_FOLLOWS = 0.55f
private const val CONTENT_FADE = 2.2f
private const val CONTENT_LATE = 0.5f

private const val MIDDLE_SIDE = 0.08f
private const val MIDDLE_TOP = 0.35f
