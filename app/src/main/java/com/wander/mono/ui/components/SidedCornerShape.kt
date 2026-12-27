package com.wander.mono.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/**
 * Rounded corners as fractions of the short side, one for the start side and one for the end, in
 * the layout direction: the buttons of a connected group, round outside and tight towards each other.
 */
internal data class SidedCornerShape(private val start: Float, private val end: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val startRadius = CornerRadius(size.minDimension * start.coerceIn(0f, ROUND_SIDE))
        val endRadius = CornerRadius(size.minDimension * end.coerceIn(0f, ROUND_SIDE))
        val ltr = layoutDirection == LayoutDirection.Ltr
        val left = if (ltr) startRadius else endRadius
        val right = if (ltr) endRadius else startRadius
        return Outline.Rounded(
            RoundRect(
                rect = size.toRect(),
                topLeft = left,
                topRight = right,
                bottomRight = right,
                bottomLeft = left,
            ),
        )
    }
}

/** Half the short side: a half circle on that side. */
internal const val ROUND_SIDE = 0.5f
