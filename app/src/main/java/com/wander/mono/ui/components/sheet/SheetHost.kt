package com.wander.mono.ui.components.sheet

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.wander.mono.ui.coverOf

/**
 * The sheets open over the launcher, each asked for by a [MonoSheet] wherever it is and drawn by the one
 * [SheetLayer], over everything, in Mono's own window. So a sheet outlives the state that asked for it for
 * as long as it takes to slide away, touches go straight back to what is under it, and the icon it is about
 * can fly to it from its row ([origins]).
 */
@Stable
class SheetHost {
    internal val entries = mutableStateListOf<SheetEntry>()

    /** The height sheets are laid out in; one at rest takes the lower part of it. */
    internal var height by mutableIntStateOf(0)

    internal val origins = IconOrigins()

    /** False while Mono is off screen: a sheet dropped then is gone at once, nothing sliding on return. */
    var animates = true

    /** Whether one is open, rather than only on its way out. */
    val isOpen: Boolean get() = entries.any { it.open }

    /** How much of what is under them the sheets cover, 0 to 1: it recedes and dims by as much. */
    val cover: Float get() = entries.maxOfOrNull { if (it.clear) 0f else coverOf(it.shown, it.back) } ?: 0f

    internal fun show(entry: SheetEntry) {
        entries.removeAll { it.id == entry.id }
        entries += entry
    }

    internal fun leave(entry: SheetEntry) {
        entry.open = false
        if (!animates) entries -= entry
    }
}

/**
 * One sheet: what it shows, whether what is behind it stays [clear], how far in it is, and how far a back
 * swipe has taken it.
 */
@Stable
internal class SheetEntry(val id: String, val clear: Boolean, private val host: SheetHost) {
    var open by mutableStateOf(true)
    var onDismiss by mutableStateOf<() -> Unit>({})
    var content by mutableStateOf<@Composable ColumnScope.(SheetDismiss) -> Unit>({})
    var state by mutableStateOf<SheetState?>(null)

    /** Its own height once laid out; 0 before. */
    var height by mutableIntStateOf(0)

    /** The icon flying between its row and this sheet's head. */
    var flight by mutableStateOf<IconFlight?>(null)

    val swipe = Animatable(0f)

    /** 0 (whole) to 1 (the far end of a back swipe). A committed swipe leaves it where the finger took it. */
    val back: Float get() = swipe.value

    /** 0 away to 1 at rest, a little more as it springs into place; under the finger, wherever that is. */
    val shown: Float
        get() {
            val sheet = state
            if (sheet == null || height == 0 || host.height == 0) return 0f
            return ((host.height - sheet.requireOffset()) / height).coerceAtLeast(0f)
        }
}

/** Where a [MonoSheet] asks to be drawn. */
val LocalSheetHost = staticCompositionLocalOf<SheetHost> { error("No SheetLayer to draw the sheet in") }

/** The sheet the content is in. */
internal val LocalSheetEntry = staticCompositionLocalOf<SheetEntry?> { null }

/** Closes a [MonoSheet] and runs what was chosen in it at once, the sheet sliding away over its effect. */
@Stable
class SheetDismiss internal constructor(private val onDismiss: () -> Unit) {
    operator fun invoke(then: () -> Unit = {}) {
        onDismiss()
        then()
    }
}
