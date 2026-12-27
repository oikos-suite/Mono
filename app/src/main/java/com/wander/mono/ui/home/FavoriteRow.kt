package com.wander.mono.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.wander.mono.R
import com.wander.mono.ui.components.AppBadge
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.AppLabel
import com.wander.mono.ui.components.Unfold
import com.wander.mono.ui.components.previewText
import com.wander.mono.ui.components.sheet.iconOrigin
import com.wander.mono.ui.theme.secondaryTextColor
import com.wander.mono.ui.theme.textAlpha

/**
 * A favourite: its icon (none in text-only mode), its name in large rounded type and, under it, what the
 * app last had to say; at the end its count, the button that opens those messages in place
 * ([MessagesButton]). As tall and as large as [metrics] makes it (spec 4.3). Its taps, holds and drags are
 * handled around it, by `ReorderableFavorite`. Past its daily limit ([overLimit]) it fades to half (not
 * with high-contrast text), and TalkBack says so.
 */
@Composable
internal fun FavoriteRow(
    row: HomeRow.App,
    icons: AppIcons,
    metrics: FavoriteRowMetrics,
    messagesOpen: Boolean,
    onToggleMessages: () -> Unit,
    modifier: Modifier = Modifier,
    overLimit: Boolean = false,
) {
    val alpha by animateFloatAsState(
        if (overLimit) textAlpha(OVER_LIMIT_ALPHA) else 1f,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    val state = listOfNotNull(
        stringResource(R.string.favorite_limit_reached).takeIf { overLimit },
        badgeState(row.badge),
    ).joinToString(", ")
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = metrics.minHeight)
            .padding(start = FavoriteRowInset, top = metrics.verticalPadding, bottom = metrics.verticalPadding)
            .graphicsLayer { this.alpha = alpha }
            .then(if (state.isEmpty()) Modifier else Modifier.semantics { stateDescription = state }),
        horizontalArrangement = Arrangement.spacedBy(FavoriteIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(row.app.key, icons, Modifier.iconOrigin(row.app.key), metrics.iconSize)
        Column(Modifier.weight(1f)) {
            AppLabel(app = row.app, badge = AppBadge.None, style = metrics.labelStyle().onWallpaper())
            RowLine(lineOf(row).takeUnless { messagesOpen })
        }
        MessagesButton(row.badge, hasMessages = row.preview != null, messagesOpen, onToggleMessages)
    }
}

/** What the row says under its name: until when home is focused on it, or its latest notification. */
@Composable
private fun lineOf(row: HomeRow.App): AnnotatedString? = when {
    row.focusedUntil != null -> AnnotatedString(stringResource(R.string.row_only_until, glanceTime(row.focusedUntil)))
    else -> row.preview?.let { previewText(it) }
}

/** One quiet line under a name, unfolding from under it as there comes to be something to say. */
@Composable
internal fun RowLine(line: AnnotatedString?) {
    Unfold(line) { shown ->
        Text(
            shown,
            style = MaterialTheme.typography.bodyMedium.onWallpaper(),
            color = secondaryTextColor(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** What a label announces for [badge], repeated where a row's own state would hide it. */
@Composable
internal fun badgeState(badge: AppBadge): String? = when (badge) {
    AppBadge.None -> null
    AppBadge.Dot -> stringResource(R.string.state_has_notifications)
    is AppBadge.Count -> pluralStringResource(R.plurals.state_notification_count, badge.count, badge.count)
}

/** How far a favourite past its daily limit fades: still readable, plainly set back. */
private const val OVER_LIMIT_ALPHA = 0.5f
