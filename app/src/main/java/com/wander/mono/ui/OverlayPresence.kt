package com.wander.mono.ui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.wander.mono.ui.components.backResistance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * How much of a surface that takes the whole window (settings, one of its pages) is in: [presence] 0 to 1
 * as it enters and leaves, from [origin] and back to it, and [back], how far a predictive back swipe has
 * taken it. Both drive the overlay and, through [cover], the layers under it, so a back swipe seeks one
 * transition: the overlay gives way and what is under it comes forward together. A committed swipe leaves
 * [back] where it was, so the overlay leaves from where the finger took it.
 */
@Stable
class OverlayPresence internal constructor(open: Boolean, private val scope: CoroutineScope) {
    /** Overshoots 0..1 briefly while springing; draw with [shown]. */
    var presence by mutableFloatStateOf(if (open) 1f else 0f)
        private set

    var back by mutableFloatStateOf(0f)
        private set

    /** Which way the last back swipe pulled it (`backLean`). */
    var lean by mutableFloatStateOf(0f)
        private set

    /** The bounds in the window of what opened it, which it grows out of; null when unknown. */
    var origin by mutableStateOf<Rect?>(null)
        private set

    internal lateinit var enterSpec: FiniteAnimationSpec<Float>
    internal lateinit var exitSpec: FiniteAnimationSpec<Float>

    private var target = open
    private var animation: Job? = null
    private var backSettle: Job? = null

    val shown: Float get() = presence.coerceIn(0f, 1f)

    /** How much the overlay covers the layers under it: they recede by this much. */
    val cover: Float get() = coverOf(shown, back)

    /** Any of it is on screen. */
    val isSeen: Boolean get() = presence > 0f

    /**
     * It was opened, out of [from], or closed; [animated] false when Mono was off screen. Closing, it is
     * gone the moment it is back in its origin: the end of the spring would only flash it there again.
     */
    fun follow(open: Boolean, animated: Boolean, from: Rect? = null) {
        if (open == target) return
        target = open
        if (open && origin != from) {
            // Opened from somewhere else while still on its way back: it starts over from there.
            presence = 0f
            origin = from
        }
        animation?.cancel()
        // Each opening starts whole, whatever the last back swipe left.
        if (open) {
            backSettle?.cancel()
            back = 0f
        }
        if (!animated) {
            presence = if (open) 1f else 0f
            return
        }
        animation = scope.launch {
            animate(presence, if (open) 1f else 0f, animationSpec = if (open) enterSpec else exitSpec) { value, _ ->
                presence = value
                if (!open && value <= 0f) {
                    presence = 0f
                    cancel()
                }
            }
        }
    }

    fun swipeBack(progress: Float, towards: Float) {
        backSettle?.cancel()
        back = progress
        lean = towards
    }

    /** The swipe was abandoned: the overlay grows back. */
    fun backCancelled() {
        backSettle?.cancel()
        backSettle = scope.launch { animate(back, 0f, animationSpec = exitSpec) { value, _ -> back = value } }
    }
}

/** The overlay's presence on the theme's motion: in on the default spatial spec, out on the fast one. */
@Composable
fun rememberOverlayPresence(open: Boolean): OverlayPresence {
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme
    val enter = motion.defaultSpatialSpec<Float>()
    val exit = motion.fastSpatialSpec<Float>()
    val presence = remember(scope) { OverlayPresence(open, scope) }
    SideEffect {
        presence.enterSpec = enter
        presence.exitSpec = exit
    }
    return presence
}

/**
 * How much an overlay [shown] that far, taken [back] by a back swipe, covers what is under it:
 * the swipe hands back up to [BACK_GIVE] of it before it commits.
 */
internal fun coverOf(shown: Float, back: Float): Float =
    shown.coerceIn(0f, 1f) * (1f - backResistance(back) * BACK_GIVE)

/** Share of an overlay's cover a full back swipe hands back to the layers under it. */
internal const val BACK_GIVE = 0.5f
