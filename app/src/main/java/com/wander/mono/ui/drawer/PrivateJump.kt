package com.wander.mono.ui.drawer

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.wander.mono.core.apps.PrivateSpaceState
import com.wander.mono.ui.theme.LocalReducedMotion
import kotlinx.coroutines.delay

/**
 * Going straight to the private space, from wherever it was [asked] for: the list's options, a search for
 * its name, the end of home's rail, its Quick Settings tile. [onReached] once the list is there.
 */
@Immutable
class PrivateJump(val asked: Boolean, val onReached: () -> Unit) {
    companion object {
        val None = PrivateJump(asked = false, onReached = {})
    }
}

/**
 * Once [jump] asks for it and the private [space] has a card, sends [listState] to it (the last [item]),
 * lights it for a moment and, still locked, asks for its lock ([onUnlock]). Returns whether it is lit.
 */
@Composable
internal fun followPrivateJump(
    jump: PrivateJump,
    listState: LazyListState,
    item: Int,
    space: PrivateSpaceState.Present?,
    onUnlock: () -> Unit,
): Boolean {
    var lit by remember { mutableStateOf(false) }
    val reducedMotion = LocalReducedMotion.current
    LaunchedEffect(jump.asked, space != null) {
        if (!jump.asked || space == null) return@LaunchedEffect
        if (reducedMotion) listState.scrollToItem(item) else listState.animateScrollToItem(item)
        lit = true
        if (space.locked) onUnlock()
        jump.onReached()
    }
    LaunchedEffect(lit) {
        delay(LIT_MS)
        lit = false
    }
    return lit
}

/** How long the card stays lit, for the eye to land on it. */
private const val LIT_MS = 1_100L
