package com.wander.mono.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.wander.mono.ui.components.backLean
import com.wander.mono.ui.components.growingContent
import com.wander.mono.ui.components.growsFrom
import com.wander.mono.ui.components.untouchable
import kotlin.coroutines.cancellation.CancellationException

/**
 * What takes the whole window over what opened it: settings, or one of its pages. It grows out of that as
 * [presence] comes in and goes back into it as it leaves, letting touches through on its way out; [corner]
 * is how round what it grows out of is. A back swipe makes it a card leaning off the swiped edge, what is
 * under it coming forward with it, then closes it through [onBack]; one begun in [content] comes first.
 */
@Composable
fun GrowingSurface(
    presence: OverlayPresence,
    open: Boolean,
    corner: Dp,
    onBack: () -> Unit,
    backEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    PredictiveBackHandler(enabled = open && backEnabled) { events ->
        try {
            events.collect { presence.swipeBack(it.progress, backLean(it.swipeEdge)) }
            onBack()
        } catch (_: CancellationException) {
            // The swipe was abandoned: it grows back, on the presence's own scope.
            presence.backCancelled()
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .then(if (open) Modifier else Modifier.untouchable())
            .growsFrom({ presence.origin }, corner, { presence.shown }, { presence.back }, { presence.lean })
            .background(MaterialTheme.colorScheme.surface)
            .growingContent({ presence.origin }) { presence.shown },
    ) {
        content()
    }
}
