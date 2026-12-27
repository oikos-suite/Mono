package com.wander.mono.ui.home

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchSource
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.widgets.MonoWidgetHostView
import com.wander.mono.data.settings.LIST_POSITIONS
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.drawer.listFadingEdges
import com.wander.mono.ui.edit.HomeEditing
import com.wander.mono.ui.edit.ReorderableWidget
import com.wander.mono.ui.edit.isMovable
import com.wander.mono.ui.home.folders.FolderOverlays
import com.wander.mono.ui.home.folders.FolderRow
import com.wander.mono.ui.home.folders.FolderViewModel
import com.wander.mono.ui.home.folders.flattenFolders
import com.wander.mono.ui.home.folders.folderMemberKeys
import com.wander.mono.ui.home.folders.openFolders
import com.wander.mono.ui.theme.schemeAnimateItem

/**
 * Home's rows: the empty state until there is a favourite, then each row in shown order. A list
 * shorter than its room sits [position] percent of the way down the free space (the default, 100,
 * keeps it at the bottom so favourites sit in the thumb zone), moving on the motion scheme. The
 * [lifted] favourites go first while headphones are connected or a routine is on, outside edit
 * mode only. The [pulse] favourite, just added, pulses once. Open folders show their favourites
 * under them, a step in; edit mode shows every favourite on its own, in the saved order, folders
 * and all. The quiet digest leads once quiet mode ends; a reply being typed on the bar dims every row
 * but its favourite's.
 */
@Composable
internal fun HomeList(
    rows: List<HomeRow>?,
    lifted: Set<AppKey>,
    listState: LazyListState,
    icons: AppIcons,
    editing: HomeEditing,
    previews: NotificationPreviewViewModel,
    pulse: AppKey?,
    onPulsed: (AppKey) -> Unit,
    position: Int,
    gutter: Dp,
    onLaunch: (LaunchableApp, LaunchSource?) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    onAppInfo: (LaunchableApp) -> Unit,
    onGrantAccess: () -> Unit,
    onOpenDrawer: () -> Unit,
    createWidgetView: (Context, Int) -> MonoWidgetHostView,
    onWidgetLongPress: (WidgetHomeRow) -> Unit,
    modifier: Modifier = Modifier,
    folders: FolderViewModel = viewModel(),
    extras: FavoriteExtrasViewModel = viewModel(),
    contextual: HomeContextViewModel = viewModel(),
) {
    val open by folders.open.collectAsStateWithLifecycle()
    val placement by animateFloatAsState(
        position.toFloat() / LIST_POSITIONS.last,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "list-position",
    )
    // A reply on the bar sets every row but its app's back.
    val replying by previews.replying.collectAsStateWithLifecycle()
    val answered = messagesFor(rows, replying)?.app?.key
    val inline = rememberInlineShortcuts(listState, editing.active)
    val favorite = rememberFavoriteWiring(icons, editing, inline, previews, extras, onLaunch, onLongPress, onAppInfo)
    MessagesFold(rows, editing.active, previews)
    // Usage has no event: today's time is read again each time home comes back.
    LifecycleStartEffect(extras) {
        extras.recheckUsage()
        onStopOrDispose {}
    }
    FolderOverlays(folders)
    // Edit mode, and the moves it saves, work on the favourites themselves, never on folders.
    val flat = rows?.let(::flattenFolders)
    LazyColumn(
        state = listState,
        modifier = modifier.then(inline.outsideTouch).listFadingEdges(listState),
        contentPadding = PaddingValues(horizontal = gutter),
        verticalArrangement = ListPlacement(placement),
    ) {
        // The prompt row is not a favourite: the empty state shows until there is one.
        if (flat != null && !editing.active && flat.none { it is HomeRow.App }) {
            item(key = "empty", contentType = "empty") {
                EmptyHome(onChooseFavorites = onOpenDrawer, modifier = schemeAnimateItem())
            }
        }
        val ordered = editing.shownRows(if (editing.showsSavedOrder) flat else rows)
        val movable = flattenFolders(ordered).filter(::isMovable).map { it.key }
        // Saved order while editing; outside it, favourites chosen for headphones or a routine go first.
        val shown = if (editing.showsSavedOrder) ordered else openFolders(liftedFirst(ordered, lifted), open)
        val inFolder = if (editing.showsSavedOrder) emptySet<String>() else folderMemberKeys(ordered, open)
        items(shown, key = { it.key }, contentType = { it::class }) { row ->
            val animated = placedItem(dragged = editing.reorder.dragging == row.key)
                .replyDim(dimmedByReply(row, answered))
            when (row) {
                is HomeRow.App -> FavoriteItem(
                    row = row,
                    wiring = favorite,
                    siblings = movable,
                    rows = flat.orEmpty(),
                    inFolder = row.key in inFolder,
                    onLeaveFolder = { folders.closeAround(row.app.key) },
                    modifier = animated.addedPulse(pulse == row.app.key) { onPulsed(row.app.key) },
                )
                is HomeRow.Folder -> FolderRow(
                    row = row,
                    icons = icons,
                    open = row.id in open,
                    onToggle = { folders.toggle(row.id) },
                    onOptions = { folders.showOptions(row.id) },
                    modifier = animated,
                )
                HomeRow.ListenerPrompt -> ListenerPromptRow(onGrantAccess, animated)
                is DigestRow -> DigestCard(
                    row,
                    icons,
                    onOpen = previews::open,
                    onLaunch = { onLaunch(it, null) },
                    onSeen = contextual::digestSeen,
                    modifier = animated,
                )
                is WidgetHomeRow -> if (editing.active) {
                    ReorderableWidget(row, movable, flat.orEmpty(), editing, animated)
                } else {
                    WidgetRow(
                        row = row,
                        createView = createWidgetView,
                        onLongPress = { onWidgetLongPress(row) },
                        modifier = animated,
                    )
                }
            }
        }
    }
}

/** A row moving to its place on the motion scheme; the [dragged] one follows the finger instead. */
@Composable
private fun LazyItemScope.placedItem(dragged: Boolean): Modifier {
    if (!dragged) return schemeAnimateItem()
    val motion = MaterialTheme.motionScheme
    return Modifier.animateItem(
        fadeInSpec = motion.defaultEffectsSpec(),
        placementSpec = null,
        fadeOutSpec = motion.fastEffectsSpec(),
    )
}

/**
 * What folds the open messages again besides their own row: Back (the bar takes it first while it holds a
 * reply, spec 8), edit mode, and their app having nothing left to show.
 */
@Composable
private fun MessagesFold(rows: List<HomeRow>?, editing: Boolean, previews: NotificationPreviewViewModel) {
    val expanded by previews.expanded.collectAsStateWithLifecycle()
    val replying by previews.replying.collectAsStateWithLifecycle()
    BackHandler(enabled = expanded != null && replying == null, previews::collapse)
    val gone = expanded != null && rows != null && messagesFor(rows, expanded) == null
    LaunchedEffect(gone, editing) {
        if (gone || editing) previews.collapse()
    }
}
