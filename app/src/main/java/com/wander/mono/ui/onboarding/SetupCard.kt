package com.wander.mono.ui.onboarding

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import com.wander.mono.ui.bar.BarRoom
import kotlin.math.roundToInt

/**
 * First-run setup's card at home's foot, as home sees it: how much of the window it takes ([room], in
 * pixels), for home's rows to stand above it ([standingAbove]), rise with it and come down as it leaves.
 */
@Stable
class SetupCard {
    /** Its height once laid out; 0 before. */
    internal var height by mutableIntStateOf(0)

    /** 0 away to 1 at rest; a spring runs a little past both. */
    internal var shown by mutableFloatStateOf(0f)

    /** Any of it is on screen. */
    internal val isSeen by derivedStateOf { shown > 0f }

    val room: Int get() = (height * shown.coerceIn(0f, 1f)).roundToInt()
}

/** Keeps what the [card] takes free at home's foot, beyond the [bars] and the bar home already keeps clear of. */
fun Modifier.standingAbove(card: SetupCard, bars: WindowInsets): Modifier = layout { measurable, constraints ->
    val clear = bars.getBottom(this) + BarRoom.roundToPx()
    val taken = (card.room - clear).coerceIn(0, constraints.maxHeight)
    val height = constraints.maxHeight - taken
    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = height))
    layout(placeable.width, constraints.maxHeight) { placeable.place(0, 0) }
}
