package com.wander.mono.ui.home.folders

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.wander.mono.R
import com.wander.mono.data.settings.IconMode
import com.wander.mono.ui.components.AppBadge
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.PressMorph
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.instantPress
import com.wander.mono.ui.components.previewText
import com.wander.mono.ui.components.sheet.iconOrigin
import com.wander.mono.ui.home.FavoriteIconGap
import com.wander.mono.ui.home.FavoriteRowInset
import com.wander.mono.ui.home.HomeCardCorner
import com.wander.mono.ui.home.HomeRow
import com.wander.mono.ui.home.LocalRowDensity
import com.wander.mono.ui.home.MessagesButton
import com.wander.mono.ui.home.RowLine
import com.wander.mono.ui.home.badgeState
import com.wander.mono.ui.home.favoriteRowMetrics
import com.wander.mono.ui.home.labelStyle
import com.wander.mono.ui.home.onWallpaper

/**
 * A folder on home, sized like a favourite: a tonal tile of its first apps' icons, its name, what one of
 * its apps last had to say (in text-only mode, with nothing to say, the names inside) and the count of
 * them all. A tap opens or closes it: its apps show under it, a step in. A hold offers its options.
 */
@Composable
internal fun FolderRow(
    row: HomeRow.Folder,
    icons: AppIcons,
    open: Boolean,
    onToggle: () -> Unit,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val metrics = favoriteRowMetrics(LocalRowDensity.current)
    val interactions = remember { MutableInteractionSource() }
    val names = row.apps.joinToString(", ") { it.app.label }
    val latest = row.apps.firstNotNullOfOrNull { it.preview }
    val state = listOfNotNull(
        stringResource(if (open) R.string.state_folder_open else R.string.state_folder_closed),
        badgeState(row.badge),
        // TalkBack still hears what is inside when the tile alone shows it.
        names.takeIf { !open },
    ).joinToString(", ")
    Row(
        modifier
            .fillMaxWidth()
            .expressivePress(interactions, PressMorph.squarer(HomeCardCorner))
            .instantPress(interactions)
            .combinedClickable(
                interactionSource = interactions,
                indication = ripple(),
                onClickLabel = stringResource(if (open) R.string.action_close_folder else R.string.action_open_folder),
                onLongClickLabel = stringResource(R.string.action_folder_options),
                // Felt as well: the long click plays its own haptic.
                onLongClick = onOptions,
                onClick = onToggle,
            )
            .semantics(mergeDescendants = true) { stateDescription = state }
            .heightIn(min = metrics.minHeight)
            .padding(start = FavoriteRowInset, top = metrics.verticalPadding, bottom = metrics.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(FavoriteIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FolderTile(row.apps.map { it.app.key }, icons, open, metrics.iconSize, Modifier.iconOrigin(row.id))
        Column(Modifier.weight(1f)) {
            Text(
                row.name,
                style = metrics.labelStyle().onWallpaper(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // Open, its apps say it themselves.
            RowLine(
                when {
                    open -> null
                    latest != null -> previewText(latest)
                    icons.mode == IconMode.TextOnly -> AnnotatedString(names)
                    else -> null
                },
            )
        }
        // Its apps carry their own counts once they show.
        MessagesButton(row.badge.takeUnless { open } ?: AppBadge.None, hasMessages = false, open, onToggle)
    }
}
