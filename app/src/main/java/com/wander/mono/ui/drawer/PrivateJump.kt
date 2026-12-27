package com.wander.mono.ui.drawer

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Going to the private space from the list's options, which sit on the bar, away from the list. */
@Stable
class PrivateJump {
    internal var asked by mutableStateOf(false)
        private set

    fun go() {
        asked = true
    }

    internal fun done() {
        asked = false
    }
}

/** Brings [item], the private space's card, into view in [listState] once [jump] asks for it. */
@Composable
internal fun FollowPrivateJump(jump: PrivateJump, listState: LazyListState, item: Int) {
    LaunchedEffect(jump.asked) {
        if (jump.asked) {
            listState.animateScrollToItem(item)
            jump.done()
        }
    }
}
