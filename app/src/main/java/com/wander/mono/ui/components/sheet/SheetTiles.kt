package com.wander.mono.ui.components.sheet

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wander.mono.ui.components.instantPress
import com.wander.mono.ui.components.rememberMonoHaptics

/**
 * [tiles] side by side as one group, round at its two ends: the one under the finger widens while the
 * others give way, and its corners round out.
 */
@Composable
fun SheetTiles(tiles: List<SheetTile>, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(start = SheetMargin, end = SheetMargin, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tiles.forEachIndexed { index, tile -> Tile(tile, first = index == 0, last = index == tiles.lastIndex) }
    }
}

@Composable
private fun RowScope.Tile(tile: SheetTile, first: Boolean, last: Boolean) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val motion = MaterialTheme.motionScheme
    val weight by animateFloatAsState(if (pressed) PRESSED_GROWTH else 1f, motion.fastSpatialSpec())
    val start by animateDpAsState(if (first || pressed) RoundCorner else JointCorner, motion.fastSpatialSpec())
    val end by animateDpAsState(if (last || pressed) RoundCorner else JointCorner, motion.fastSpatialSpec())
    val haptics = rememberMonoHaptics()
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = {
            haptics.confirm()
            tile.onClick()
        },
        modifier = Modifier.weight(weight).heightIn(min = 84.dp).instantPress(interaction),
        shape = RoundedCornerShape(topStart = start, topEnd = end, bottomEnd = end, bottomStart = start),
        color = if (tile.main) scheme.primaryContainer else scheme.surfaceContainerHighest,
        contentColor = if (tile.main) scheme.onPrimaryContainer else scheme.onSurface,
        interactionSource = interaction,
    ) {
        Column(
            Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(painterResource(tile.symbol), null)
            // One line: a word that does not fit steps its size down rather than wrapping.
            BasicText(
                tile.label,
                style = MaterialTheme.typography.labelLarge.copy(LocalContentColor.current),
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 13.sp),
                modifier = Modifier.semantics { contentDescription = tile.spoken },
            )
        }
    }
}

private val RoundCorner = 28.dp
private val JointCorner = 14.dp
private const val PRESSED_GROWTH = 1.35f
