package com.wander.mono.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin

/**
 * How everything that opens in place opens (the day under the clock, messages and shortcuts under
 * their app, the quiet digest): down from what was touched, settling from a little smaller, and back up
 * into it the same way. [value] is what it shows, null for closed; the last one stays drawn while it
 * folds away, so nothing blinks out before the motion ends.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun <T : Any> Unfold(value: T?, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) {
    val transition = updateTransition(value, label = "unfold")
    transition.AnimatedVisibility(
        visible = { it != null },
        modifier = modifier,
        enter = unfoldIn(),
        exit = foldOut(),
    ) {
        (transition.targetState ?: transition.currentState)?.let { content(it) }
    }
}

/** [Unfold] for content that has nothing to remember: [open] shows it. */
@Composable
fun Unfold(open: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    AnimatedVisibility(visible = open, modifier = modifier, enter = unfoldIn(), exit = foldOut()) { content() }
}

@Composable
private fun unfoldIn(): EnterTransition {
    val motion = MaterialTheme.motionScheme
    return expandVertically(motion.defaultSpatialSpec(), Alignment.Top) +
        scaleIn(motion.defaultSpatialSpec(), FOLDED_SCALE, FoldOrigin) +
        fadeIn(motion.defaultEffectsSpec())
}

@Composable
private fun foldOut(): ExitTransition {
    val motion = MaterialTheme.motionScheme
    return shrinkVertically(motion.defaultSpatialSpec(), Alignment.Top) +
        scaleOut(motion.defaultSpatialSpec(), FOLDED_SCALE, FoldOrigin) +
        fadeOut(motion.fastEffectsSpec())
}

/** What unfolds hangs from its top edge. */
private val FoldOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 0f)

private const val FOLDED_SCALE = 0.94f
