package com.wander.mono.ui.edit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.wander.mono.R
import com.wander.mono.ui.components.SegmentInner
import com.wander.mono.ui.components.SegmentOuter

/** How far a dragged row has risen, 0 at rest to 1 lifted, on the motion scheme's fast spatial spec. */
@Composable
internal fun animateLift(lifted: Boolean): State<Float> =
    animateFloatAsState(if (lifted) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "lift")

/** A slight scale while lifted; for the whole dragged item, its cards and placeholders alike. */
internal fun Modifier.liftScale(lift: State<Float>): Modifier = graphicsLayer {
    val scale = 1f + LIFT_SCALE * lift.value
    scaleX = scale
    scaleY = scale
}

/** Where an edit card sits in the list: its outer corners round off the list's two ends. */
internal class EditPlace(val first: Boolean, val last: Boolean) {
    companion object {
        /** The place of the row keyed [key] among [siblings]. */
        fun of(key: String, siblings: List<String>) =
            EditPlace(first = siblings.firstOrNull() == key, last = siblings.lastOrNull() == key)
    }
}

/**
 * The container of an edit card: one segment of the list, square to its neighbours and round at the
 * list's ends ([place]), which rounds all over, brightens and casts a shadow as it lifts. The shadow
 * is drawn by this layer, so the card is clipped to the same shape.
 */
@Composable
internal fun Modifier.editCard(lift: State<Float>, place: EditPlace): Modifier {
    val scheme = MaterialTheme.colorScheme
    return graphicsLayer {
        val risen = lift.value.coerceIn(0f, 1f)
        val top = lerp(if (place.first) SegmentOuter else SegmentInner, SegmentOuter, risen)
        val bottom = lerp(if (place.last) SegmentOuter else SegmentInner, SegmentOuter, risen)
        shadowElevation = LIFT_ELEVATION.toPx() * risen
        shape = RoundedCornerShape(top, top, bottom, bottom)
        clip = true
    }.background(lerp(scheme.surfaceContainer, scheme.surfaceContainerHighest, lift.value.coerceIn(0f, 1f)))
}

/** The grip a row is dragged by; [handle] carries its gesture. */
@Composable
internal fun DragHandle(handle: Modifier) {
    Icon(
        painterResource(R.drawable.sym_drag_indicator),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = handle.padding(12.dp).size(24.dp),
    )
}

private const val LIFT_SCALE = 0.03f
private val LIFT_ELEVATION = 8.dp
