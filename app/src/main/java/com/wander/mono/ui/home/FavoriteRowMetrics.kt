package com.wander.mono.ui.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wander.mono.data.settings.RowDensity

/** A favourite row's measures at one [RowDensity] (spec 4.3), all in one place. */
internal data class FavoriteRowMetrics(
    val minHeight: Dp,
    val verticalPadding: Dp,
    val iconSize: Dp,
    val labelSize: TextUnit,
)

internal fun favoriteRowMetrics(density: RowDensity): FavoriteRowMetrics = when (density) {
    RowDensity.Compact -> FavoriteRowMetrics(52.dp, verticalPadding = 4.dp, iconSize = 36.dp, labelSize = 21.sp)
    RowDensity.Default -> FavoriteRowMetrics(60.dp, verticalPadding = 6.dp, iconSize = 42.dp, labelSize = 23.sp)
    RowDensity.Comfortable -> FavoriteRowMetrics(68.dp, verticalPadding = 8.dp, iconSize = 46.dp, labelSize = 25.sp)
}

/** The same row inside an open folder: a step smaller all round, so the folder still leads. */
internal fun FavoriteRowMetrics.inFolder(): FavoriteRowMetrics = copy(
    minHeight = minHeight - MEMBER_STEP,
    iconSize = iconSize - MEMBER_STEP,
    labelSize = (labelSize.value - MEMBER_LABEL_STEP).sp,
)

/** A favourite's name: the headline face at a lighter weight, so a long list of them stays calm. */
@Composable
internal fun FavoriteRowMetrics.labelStyle(): TextStyle = MaterialTheme.typography.headlineSmall.copy(
    fontWeight = FontWeight.Medium,
    fontSize = labelSize,
    lineHeight = labelSize * LABEL_LINE,
)

/** A favourite row's inset on both sides: its press reaches the list's edge, its icon lines up with the clock. */
internal val FavoriteRowInset = 16.dp

/** The space between a favourite's icon and its name. */
internal val FavoriteIconGap = 18.dp

/** How far a folder's favourites sit in from the folder itself. */
internal val FolderIndent = 28.dp

/**
 * Where a favourite's name starts, so what hangs under it (its shortcuts) lines up with the name rather
 * than the icon. With no icons ([iconsShown] false) names start at the row's inset.
 */
internal fun FavoriteRowMetrics.labelStart(iconsShown: Boolean): Dp =
    if (iconsShown) FavoriteRowInset + iconSize + FavoriteIconGap else FavoriteRowInset

private val MEMBER_STEP = 8.dp
private const val MEMBER_LABEL_STEP = 4f
private const val LABEL_LINE = 1.25f
