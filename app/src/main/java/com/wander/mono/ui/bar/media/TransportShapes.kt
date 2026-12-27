package com.wander.mono.ui.bar.media

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import com.wander.mono.ui.components.ROUND_SIDE
import com.wander.mono.ui.components.SidedCornerShape

/**
 * Play/pause's shape says the state, as in Wanda: a pill while paused, a rounded square while
 * playing, tighter under the finger.
 */
@Composable
internal fun rememberPlayPauseShape(isPlaying: Boolean, isPressed: Boolean): Shape {
    val target = when {
        isPressed -> PRESSED
        else -> playPauseCorner(isPlaying)
    }
    val corner by animateFloatAsState(target, MaterialTheme.motionScheme.fastSpatialSpec(), label = "play-corner")
    return SidedCornerShape(start = corner, end = corner)
}

/** Play/pause's corners at rest, as a share of its height. */
internal fun playPauseCorner(isPlaying: Boolean): Float = if (isPlaying) PLAYING else ROUND_SIDE

private const val PLAYING = 0.3f
private const val PRESSED = 0.22f
