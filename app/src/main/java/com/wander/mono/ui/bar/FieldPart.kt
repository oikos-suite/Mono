package com.wander.mono.ui.bar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.wander.mono.ui.components.FollowDrag
import com.wander.mono.ui.home.NotificationRow

/** What the bar's field is for right now. Anything but [Search] takes the whole bar. */
sealed interface BarField {
    /** Finds anything, or opens the app chosen for the button. */
    data object Search : BarField

    /** Answers [row]'s notification without leaving home. */
    data class Reply(val row: NotificationRow) : BarField

    /** Edit mode's tools. */
    data object Edit : BarField
}

/**
 * The bar's other part, at its end, the thumb's side: a round button at rest, a search field over the
 * drawer or with nothing live, and the whole bar while replying or editing. It changes what it holds
 * in place, one content fading into the next; [pull] is what a vertical drag on it moves.
 */
@Composable
internal fun FieldPart(
    field: BarField,
    pose: () -> BarPose,
    pull: FollowDrag,
    search: @Composable () -> Unit,
    reply: @Composable (NotificationRow) -> Unit,
    edit: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val drag by rememberUpdatedState(pull)
    CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
        Box(
            modifier
                .graphicsLayer {
                    shape = fieldShape(pose())
                    clip = true
                }
                .background(scheme.surfaceContainerHigh)
                .draggable(
                    rememberDraggableState { drag.dragBy(it) },
                    Orientation.Vertical,
                    enabled = field is BarField.Search,
                    onDragStopped = { drag.release(it) },
                ),
        ) {
            AnimatedContent(
                targetState = field,
                contentKey = { it::class },
                transitionSpec = {
                    (fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())).using(null)
                },
                label = "bar-field",
            ) {
                when (it) {
                    BarField.Search -> search()
                    is BarField.Reply -> reply(it.row)
                    BarField.Edit -> edit()
                }
            }
        }
    }
}
