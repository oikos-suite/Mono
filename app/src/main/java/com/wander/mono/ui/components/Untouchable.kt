package com.wander.mono.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics

/**
 * Leaves this where it is drawn but takes it away from the finger: on its way out it is only a picture,
 * and touches go to what is under it already. It is laid far beside the window and drawn back in place.
 */
fun Modifier.untouchable(): Modifier =
    clearAndSetSemantics {}
        .graphicsLayer { translationX = size.width * AWAY }
        .drawWithContent { translate(left = -size.width * AWAY) { this@drawWithContent.drawContent() } }

/** How far beside the window, in its own widths. */
private const val AWAY = 4f
