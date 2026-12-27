package com.wander.mono.ui.components

import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * A layer blurred out of focus as far as [depth] (0 to 1), with [blur] and on Android 12 and up
 * (the first with render effects); no blur otherwise. It neither dims nor scales.
 */
fun Modifier.outOfFocus(depth: () -> Float, blur: Boolean): Modifier = graphicsLayer {
    renderEffect = blurEffect(DEPTH_BLUR.toPx() * depth().coerceIn(0f, 1f), blur)
}

/**
 * The dim over a layer behind a surface: a light one where the layer also blurs, the blur already
 * setting it apart; [scrim] in full where it cannot (motion reduced, or before Android 12).
 */
fun depthScrim(scrim: Color, blur: Boolean): Color = if (blurs(blur)) scrim.copy(alpha = BLURRED_DIM) else scrim

/** Whether a [blur] asked for can be drawn: render effects came with Android 12. */
private fun blurs(blur: Boolean): Boolean = blur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** A blur under a pixel is invisible; dropping it then spares the GPU the pass. */
private fun blurEffect(radius: Float, blur: Boolean): RenderEffect? =
    if (blurs(blur) && radius >= 1f) BlurEffect(radius, radius) else null

/** How out of focus the layer under a surface gets when fully behind it. */
private val DEPTH_BLUR = 32.dp

/** The dim over a blurred layer, as alpha: light, as the blur does most of the work. */
private const val BLURRED_DIM = 0.14f
