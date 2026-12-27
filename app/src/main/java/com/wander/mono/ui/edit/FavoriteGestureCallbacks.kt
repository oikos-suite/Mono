package com.wander.mono.ui.edit

/** What a favourite row does with its gestures; read fresh on every event. */
internal class FavoriteGestureCallbacks(
    val editing: Boolean,
    val onTap: () -> Unit,
    /** Outside edit mode, the finger moved sideways before the hold, by so many px. */
    val onSwipe: (Float) -> Unit,
    /** That swipe's finger lifted, at a velocity in px/s. */
    val onSwipeEnd: (Float) -> Unit,
    /** The hold timeout passed: the moment for the pick-up haptic. */
    val onHeld: () -> Unit,
    /** The hold timeout passed outside edit mode: the row's options, open while the finger is down. */
    val onHold: () -> Unit,
    /** The finger moved on after [onHold]: the options close at once and the row lifts into a drag. */
    val onHoldCancelled: () -> Unit,
    /** Held: the row lifts, entering edit mode first when needed. */
    val onLift: () -> Unit,
    val onDrag: (Float) -> Unit,
    val onDrop: () -> Unit,
)
