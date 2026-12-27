package com.wander.mono.ui.bar

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.FollowDrag
import com.wander.mono.ui.components.backResistance
import com.wander.mono.ui.components.rememberMonoHaptics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The bar's live part: which page it shows, and how far it is pulled open. Pulled up it follows the
 * finger and springs open or closed when let go, by the fling or past [THRESHOLD] of its travel; a tap,
 * back or a tap elsewhere on home ([open], [close]) goes the same way on the same spring.
 */
@Stable
class BarState internal constructor(private val scope: CoroutineScope) : FollowDrag {
    /** 0 at rest, 1 open; overshoots a little while springing. */
    var expansion by mutableFloatStateOf(0f)
        private set

    /** Open, or on its way: what back and a tap elsewhere close. */
    var isOpen by mutableStateOf(false)
        private set

    /** The [BarPage.key] shown; [turn] gives the way the last change went, 1 for the next, -1 back. */
    internal var page by mutableStateOf<String?>(null)
        private set
    internal var turn by mutableIntStateOf(1)
        private set

    /** Pixels the live part's top rises through from rest to open. */
    internal var travel = 1f
        set(value) {
            field = value.coerceAtLeast(1f)
        }

    internal var flingVelocity = 0f
    internal lateinit var spec: FiniteAnimationSpec<Float>
    internal var onArm: () -> Unit = {}

    override var isDragging = false
        private set
    private var animation: Job? = null

    fun open() = settle(open = true)

    fun close() = settle(open = false)

    /** Shows the page [key], sliding the way [direction] says. */
    internal fun show(key: String?, direction: Int = 1) {
        if (key == page) return
        turn = direction
        page = key
    }

    /** The page [step] further along [pages], round again past the last. */
    internal fun turnBy(step: Int, pages: List<BarPage>) {
        if (pages.size < 2) return
        val at = pages.indexOfFirst { it.key == page }.coerceAtLeast(0)
        show(pages[(at + step).mod(pages.size)].key, step)
    }

    override fun dragBy(deltaY: Float) {
        if (!isDragging) {
            animation?.cancel()
            isDragging = true
        }
        val wasArmed = armed()
        expansion = (expansion - deltaY / travel).coerceIn(0f, 1f)
        if (!wasArmed && armed()) onArm()
    }

    override fun release(velocityY: Float) {
        if (!isDragging) return
        isDragging = false
        val open = when {
            velocityY < -flingVelocity -> true
            velocityY > flingVelocity -> false
            else -> armed() != isOpen
        }
        settle(open, -velocityY / travel)
    }

    /** Predictive back: the open player gives way a little as the gesture grows. */
    internal fun back(progress: Float) {
        animation?.cancel()
        expansion = 1f - backResistance(progress) * BACK_TRAVEL
    }

    /** Whether letting go now would change what the drag started from. */
    private fun armed(): Boolean = if (isOpen) expansion < 1f - THRESHOLD else expansion > THRESHOLD

    private fun settle(open: Boolean, velocity: Float = 0f) {
        isDragging = false
        isOpen = open
        animation?.cancel()
        animation = scope.launch {
            animate(expansion, if (open) 1f else 0f, velocity, spec) { value, _ -> expansion = value }
        }
    }

    private companion object {
        /** Share of the travel past which a slow release changes state. */
        const val THRESHOLD = 0.3f

        /** How much of the travel a full back gesture takes the player before it lets go. */
        const val BACK_TRAVEL = 0.2f
    }
}

/** The bar's state on the theme's motion: the default spatial spring, open and closed alike. */
@Composable
fun rememberBarState(): BarState {
    val scope = rememberCoroutineScope()
    val haptics = rememberMonoHaptics()
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val fling = with(LocalDensity.current) { FLING_VELOCITY.toPx() }
    val state = remember(scope) { BarState(scope).also { it.spec = spec } }
    SideEffect {
        state.spec = spec
        state.flingVelocity = fling
        state.onArm = haptics::threshold
    }
    return state
}

/** A press anywhere on this closes [bar] when it is open, and still goes to whatever it landed on. */
fun Modifier.closesOnPress(bar: BarState): Modifier = pointerInput(bar) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (bar.isOpen) bar.close()
    }
}

/** Per second: a flick at least this fast opens or closes the player whatever its position. */
private val FLING_VELOCITY = 400.dp
