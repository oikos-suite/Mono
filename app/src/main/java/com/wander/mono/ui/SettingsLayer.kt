package com.wander.mono.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.sheet.IconOrigins

/**
 * Settings over home (and over the drawer when opened from it, so back returns there), growing out of what
 * was touched to open it (the last touch [origins] noted) as [presence] comes in, and back there; what is under
 * it recedes by the same presence ([recede]). Back on the hub closes it through [onBack]. [animateExit] is
 * false when it was closed while Mono was not on screen: nothing to animate.
 */
@Composable
fun SettingsLayer(
    presence: OverlayPresence,
    open: Boolean,
    animateExit: Boolean,
    origins: IconOrigins,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val reach = with(LocalDensity.current) { TouchReach.toPx() }
    LaunchedEffect(open, animateExit) {
        val from = origins.touched.takeIf { it.isSpecified }?.let { Rect(it, reach) }
        presence.follow(open, animated = open || animateExit, from)
    }
    if (open || presence.isSeen) GrowingSurface(presence, open, TouchReach, onBack, content = content)
}

/** How far around the finger settings starts from. */
private val TouchReach = 28.dp
