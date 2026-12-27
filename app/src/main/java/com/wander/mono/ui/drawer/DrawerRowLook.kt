package com.wander.mono.ui.drawer

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wander.mono.ui.home.LocalWallpaperTextShadow
import com.wander.mono.ui.home.onWallpaper
import com.wander.mono.ui.theme.secondaryTextColor

/** Whether the row stands on the top search result's card: larger, its symbol on the accent. */
internal val LocalTopHit = compositionLocalOf { false }

/** The name of an app, or of anything else search finds: home's face, a step smaller. */
@Composable
internal fun rowTitleStyle(): TextStyle {
    val size = if (LocalTopHit.current) TOP_TITLE else ROW_TITLE
    return MaterialTheme.typography.headlineSmall
        .copy(fontWeight = FontWeight.Medium, fontSize = size, lineHeight = size * TITLE_LINE)
        .onWallpaper()
}

/** What a row says under its name. */
@Composable
internal fun rowDetailStyle(): TextStyle = MaterialTheme.typography.bodyMedium.onWallpaper()

/** [rowDetailStyle]'s colour: quiet over the list, the card's own on the top result. */
@Composable
internal fun rowDetailColor(): Color = if (LocalTopHit.current) LocalContentColor.current else secondaryTextColor()

/** Rows on a card of the drawer rather than on its background: no shadow under their text. */
@Composable
internal fun OnCard(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalWallpaperTextShadow provides null, content = content)
}

/** The word over a group of results, quiet: the results are what is read. */
@Composable
internal fun GroupLabel(@StringRes label: Int, modifier: Modifier = Modifier) {
    Text(
        stringResource(label),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold).onWallpaper(),
        color = secondaryTextColor(),
        modifier = modifier
            .padding(start = ListMargin + RowInset, end = ListMargin + RowInset, top = 14.dp, bottom = 4.dp)
            .semantics { heading() },
    )
}

/** The icon of an app, or the symbol standing in for one, in every row. */
internal val RowIcon = 42.dp

/** A row's own inset: its press reaches further out than what it shows. */
internal val RowInset = 16.dp

/** How far the drawer's rows and cards stand from the edge the rail is not on. */
internal val ListMargin = 12.dp

/** The least a row takes: a comfortable thumb's width, icons or not. */
internal val MIN_ROW_HEIGHT = 60.dp

private val ROW_TITLE = 20.sp
private val TOP_TITLE = 22.sp
private const val TITLE_LINE = 1.25f
