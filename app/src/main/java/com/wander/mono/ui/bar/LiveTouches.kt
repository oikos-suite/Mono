package com.wander.mono.ui.bar

import com.wander.mono.ui.components.FollowDrag

/** What the live part's touches do: [pull] is what a vertical drag moves while the part does not open. */
internal class LiveTouches(
    val pull: FollowDrag,
    val onOptions: (BarPage) -> Unit,
    val swipeToSkip: Boolean,
)
