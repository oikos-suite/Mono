package com.wander.mono.ui.components.sheet

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.wander.mono.ui.theme.LocalReducedMotion
import kotlin.math.abs

/**
 * Where the icons that can open a sheet stand ([iconOrigin]), and where the finger last came down: the
 * same app can be on home and in the drawer over it, and the row under the finger is the one it left from.
 */
@Stable
class IconOrigins {
    private val icons = mutableSetOf<IconOriginNode>()
    internal var touched = Offset.Unspecified

    internal fun add(icon: IconOriginNode) {
        icons += icon
    }

    internal fun remove(icon: IconOriginNode) {
        icons -= icon
    }

    /** The bounds in the window of the icon of [key] in the row just touched; null when none is there. */
    internal fun of(key: Any): Rect? {
        if (touched.isUnspecified) return null
        return icons.filter { it.key == key }
            .mapNotNull { it.bounds() }
            .filter { abs(it.center.y - touched.y) < it.height }
            .minByOrNull { abs(it.center.y - touched.y) }
    }
}

/** Notes where each touch lands for [IconOrigins], without taking part in it. */
fun Modifier.notesTouches(host: SheetHost): Modifier = pointerInput(host) {
    awaitEachGesture {
        host.origins.touched = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).position
    }
}

/** An icon a sheet about [key] can take off from. */
fun Modifier.iconOrigin(key: Any): Modifier = this then IconOriginElement(key)

private data class IconOriginElement(val key: Any) : ModifierNodeElement<IconOriginNode>() {
    override fun create() = IconOriginNode(key)

    override fun update(node: IconOriginNode) {
        node.key = key
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "iconOrigin"
        value = key
    }
}

internal class IconOriginNode(var key: Any) :
    Modifier.Node(),
    LayoutAwareModifierNode,
    CompositionLocalConsumerModifierNode {
    private var origins: IconOrigins? = null
    private var placed: LayoutCoordinates? = null

    override fun onAttach() {
        origins = currentValueOf(LocalSheetHost).origins.also { it.add(this) }
    }

    override fun onDetach() {
        origins?.remove(this)
        origins = null
        placed = null
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        placed = coordinates
    }

    fun bounds(): Rect? = placed?.takeIf { it.isAttached }?.rectInRoot()
}

/** An icon on its way from [origin], in the window, to its place in the sheet's head, drawn by [icon]. */
@Stable
internal class IconFlight(val origin: Rect, val icon: @Composable () -> Unit) {
    /** Its place in the head, while that is laid out. */
    var landing: LayoutCoordinates? = null

    /** Where it is with the sheet this far in: at its row, in the head, or on the line between them. */
    fun at(shown: Float): Rect? =
        landing?.takeIf { it.isAttached }?.let { lerp(origin, it.rectInRoot(), shown.coerceIn(0f, 1f)) }
}

/** In the air: the head leaves the icon to [FlyingIcon] until the sheet is at rest. */
internal val SheetEntry.iconFlies: Boolean get() = flight != null && shown < AT_REST

/**
 * The [icon] at the head of a sheet about [key]: it flies in from the row that was held, and back to it as
 * the sheet goes. Opened from anywhere else, or with motion reduced, it is simply there.
 */
@Composable
internal fun ArrivingIcon(key: Any, icon: @Composable () -> Unit) {
    val entry = LocalSheetEntry.current
    val origins = LocalSheetHost.current.origins
    val still = LocalReducedMotion.current
    val flight = remember(key, entry) {
        val from = if (still) null else origins.of(key)
        from?.let { IconFlight(it, icon) }.also { entry?.flight = it }
    }
    Box(
        Modifier
            .onPlaced { flight?.landing = it }
            .graphicsLayer { alpha = if (flight != null && entry?.iconFlies == true) 0f else 1f },
    ) {
        icon()
    }
}

/** The icon of [entry]'s [flight] in the air, over the sheet and what is under it. */
@Composable
internal fun FlyingIcon(flight: IconFlight, entry: SheetEntry) {
    Box(
        Modifier.clearAndSetSemantics {}.graphicsLayer {
            val at = if (entry.iconFlies) flight.at(entry.shown) else null
            alpha = if (at == null || entry.shown == 0f) 0f else 1f
            if (at != null && size.width > 0f) {
                transformOrigin = TransformOrigin(0f, 0f)
                translationX = at.left
                translationY = at.top
                scaleX = at.width / size.width
                scaleY = at.height / size.height
            }
        },
    ) {
        flight.icon()
    }
}

/** Its corners as drawn, whatever scales it on the way, and not cut to what of it is visible. */
private fun LayoutCoordinates.rectInRoot(): Rect =
    Rect(localToRoot(Offset.Zero), localToRoot(Offset(size.width.toFloat(), size.height.toFloat())))

/** A sheet this far in has landed, whatever its spring still has to settle. */
private const val AT_REST = 0.999f
