package com.wander.mono.ui.drawer

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.theme.capFontScale
import kotlin.math.roundToInt

/**
 * The letter being scrubbed, shown beside the finger, just clear of the bowed letters: a drop on the
 * accent, its tip to the rail, that pops in as the scrub starts, stays right by the finger and shrinks
 * back and fades on release; the letter in it simply changes as the finger moves on. It stays on the
 * rail, [railHeight] tall, at either end, and on the list's side of it: left of a rail on the right
 * ([mirror] 1f), right of one on the left (-1f), in screen terms whatever the layout direction. [modifier] places it at the rail's top corner on that side. With a [symbol]
 * (the private space's lock) it shows that instead.
 */
@Composable
internal fun RailBubble(
    letter: String,
    @DrawableRes symbol: Int?,
    visible: Boolean,
    fingerY: () -> Float,
    railHeight: () -> Float,
    bow: () -> Float,
    mirror: Float,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val fade by animateFloatAsState(if (visible) 1f else 0f, motion.defaultEffectsSpec())
    val grow by animateFloatAsState(if (visible) 1f else 0f, motion.fastSpatialSpec())
    if (fade == 0f) return

    Box(
        modifier
            .absoluteOffset {
                val size = BUBBLE_SIZE.toPx()
                IntOffset(
                    x = RailMath.bubbleX(mirror, BUBBLE_GAP.toPx(), size, bow()).roundToInt(),
                    y = RailMath.bubbleTop(fingerY(), size, railHeight()).roundToInt(),
                )
            }
            .size(BUBBLE_SIZE)
            .graphicsLayer {
                alpha = fade
                val scale = SMALLEST + (1f - SMALLEST) * grow
                scaleX = scale
                scaleY = scale
                // The drop's tight corner, turned to face the rail.
                rotationZ = -TIP_TURN * mirror
            }
            .background(MaterialTheme.colorScheme.primary, if (mirror > 0f) DropToRight else DropToLeft),
        contentAlignment = Alignment.Center,
    ) {
        val upright = Modifier.graphicsLayer { rotationZ = TIP_TURN * mirror }
        if (symbol != null) {
            Icon(
                painterResource(symbol),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = upright.size(SYMBOL_SIZE),
            )
        } else {
            // Swapped at once, never rolled: mid-roll, a fast scrub shows two letters at a time.
            Text(
                letter,
                // Capped, so the letter stays inside the circle at the largest font sizes.
                style = MaterialTheme.typography.headlineLarge.capFontScale(GLYPH_MAX_FONT_SCALE),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = upright,
            )
        }
    }
}

private val BUBBLE_SIZE = 72.dp

/** Round but for one corner, which [TIP_TURN] points at the rail. */
private val DropToRight = AbsoluteRoundedCornerShape(50, 50, TIP_CORNER, 50)
private val DropToLeft = AbsoluteRoundedCornerShape(50, 50, 50, TIP_CORNER)

private const val TIP_CORNER = 11
private const val TIP_TURN = 45f

private val SYMBOL_SIZE = 32.dp

/** headlineLarge grows with the font scale up to this inside the bubble: still clear of its edges. */
private const val GLYPH_MAX_FONT_SCALE = 1.3f

/** Space between the bubble and the bowed letter under the finger. */
private val BUBBLE_GAP = 8.dp

/** The bubble's scale when it starts to grow in, and when it has shrunk away. */
private const val SMALLEST = 0.6f
