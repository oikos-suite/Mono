package com.wander.mono.ui.home

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.wander.mono.R
import com.wander.mono.data.SwipeAction
import com.wander.mono.ui.components.Unfold
import com.wander.mono.ui.edit.ReorderableFavorite
import com.wander.mono.ui.edit.SwipeLeft

/**
 * One favourite of the list with its shortcuts and messages. [inFolder], it sits a step in and smaller,
 * under its open folder, which launching it closes again ([onLeaveFolder]).
 */
@Composable
internal fun FavoriteItem(
    row: HomeRow.App,
    wiring: FavoriteWiring,
    siblings: List<String>,
    rows: List<HomeRow>,
    inFolder: Boolean,
    onLeaveFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val key = row.app.key
    val metrics = favoriteRowMetrics(LocalRowDensity.current)
    val messages = row.messages
    val open = messages != null && wiring.expanded == messages.key && !wiring.editing.active
    ReorderableFavorite(
        row = row,
        icons = wiring.icons,
        siblings = siblings,
        rows = rows,
        editing = wiring.editing,
        onLaunch = { source ->
            if (inFolder) onLeaveFolder()
            wiring.onLaunch(row.app, source)
        },
        onLongPress = { wiring.onLongPress(row.app) },
        onAppInfo = { wiring.onAppInfo(row.app) },
        messagesOpen = open,
        onMessages = messages?.let { { wiring.previews.toggle(it) } },
        inline = wiring.inline,
        modifier = if (inFolder) modifier.padding(start = FolderIndent) else modifier,
        metrics = if (inFolder) metrics.inFolder() else metrics,
        swipeLeft = wiring.swipes[key]?.let { action -> swipeLeft(action, row, wiring) },
        overLimit = key in wiring.overLimit,
    ) {
        Unfold(messages.takeIf { open }) { MessagesCard(it, wiring.previews) }
    }
}

/** The favourite's swipe left as the row shows it; a shortcut goes by its own name while its app still has it. */
@Composable
private fun swipeLeft(action: SwipeAction, row: HomeRow.App, wiring: FavoriteWiring): SwipeLeft {
    val key = row.app.key
    val label = when (action) {
        SwipeAction.AppInfo -> stringResource(R.string.sheet_app_info)
        is SwipeAction.Shortcut -> wiring.inline.shortcutsOf(key).firstOrNull { it.id == action.id }?.label
            ?: stringResource(R.string.swipe_shortcut_action, row.app.label)
    }
    val icon = if (action == SwipeAction.AppInfo) R.drawable.sym_info else R.drawable.sym_arrow_outward
    return SwipeLeft(label, icon) { wiring.runSwipe(key, action) }
}
