package com.wander.mono.ui.drawer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.home.onWallpaper
import com.wander.mono.ui.theme.schemeAnimateItem

/**
 * The list's [groups], one item each so the rail's indexes match the list's, every row making its
 * [entrance] in order from the top of the screen as the drawer opens. A group [shows] is false for
 * fades out, while a finger holds another letter on the rail.
 */
internal fun LazyListScope.appGroupItems(
    groups: List<AppGroup>,
    icons: AppIcons,
    listState: LazyListState,
    entrance: ListEntrance,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    columns: Int,
    shows: (Int) -> Boolean,
) {
    // Where each group's first row falls in a count of rows from the top of the list.
    val starts = groups.runningFold(0) { at, group -> at + group.entries.size }
    itemsIndexed(groups, key = { _, group -> group.key }) { index, group ->
        // Read once, as the group composes, and not observed (scrolling must not recompose it): rows
        // count from the first on screen, not the top of the list.
        val firstShown = remember {
            Snapshot.withoutReadObservation { starts.getOrElse(listState.firstVisibleItemIndex) { 0 } }
        }
        AppGroupItem(
            group,
            icons,
            onLaunchApp,
            onLongPress,
            rowEntrance = { row -> entranceMotion(entrance, starts[index] + row - firstShown) },
            modifier = schemeAnimateItem().heldFade(shows(index)),
            columns = columns,
        )
    }
}

/**
 * One group of the drawer's list: its apps straight on the drawer's background, each making its
 * [rowEntrance], its letter in the margin on the line of the first one ([GroupMark]). Sorted by install,
 * there is no letter to give a margin to: each app says how long ago it came instead, as new ones do.
 * Home draws the letter a finger holds on its rail with it too, so the drawer it lands in shows the very
 * same group in the same place. With room for more than one of its [columns], it is read across, then down.
 */
@Composable
internal fun AppGroupItem(
    group: AppGroup,
    icons: AppIcons,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    rowEntrance: @Composable (Int) -> Modifier,
    modifier: Modifier = Modifier,
    columns: Int = 1,
) {
    val margin = if (group.head is GroupHead.Age) 0.dp else LetterMargin
    Box(modifier) {
        if (group.head !is GroupHead.Age) GroupMark(group.head, rowEntrance(0))
        Columns(group.entries, columns, Modifier.padding(start = margin)) { at, entry ->
            DrawerAppRow(
                entry = entry,
                icons = icons,
                onLaunch = { onLaunchApp(entry.app) },
                onLongPress = { onLongPress(entry.app) },
                modifier = rowEntrance(at),
                note = if (group.head is GroupHead.Letter) null else installedNote(entry.app.installedAt),
            )
        }
    }
}

/** The [entries] in as many [columns], read across, then down; each [row] is given its place among them. */
@Composable
private fun Columns(
    entries: List<DrawerEntry>,
    columns: Int,
    modifier: Modifier,
    row: @Composable (Int, DrawerEntry) -> Unit,
) {
    Column(modifier) {
        if (columns == 1) {
            entries.forEachIndexed { at, entry -> row(at, entry) }
        } else {
            entries.withIndex().chunked(columns).forEach { line ->
                Row {
                    line.forEach { (at, entry) -> Box(Modifier.weight(1f)) { row(at, entry) } }
                    if (line.size < columns) Spacer(Modifier.weight((columns - line.size).toFloat()))
                }
            }
        }
    }
}

/** What the group stands for, in the margin beside its first app: its letter, or a star for new apps. */
@Composable
private fun GroupMark(head: GroupHead, modifier: Modifier = Modifier) {
    Box(
        modifier.size(LetterMargin, MIN_ROW_HEIGHT).semantics(mergeDescendants = true) { heading() },
        contentAlignment = Alignment.Center,
    ) {
        if (head is GroupHead.Letter) {
            Text(
                head.letter,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold).onWallpaper(),
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            Icon(
                painterResource(R.drawable.sym_star_filled),
                stringResource(R.string.drawer_group_new),
                Modifier.size(16.dp),
                MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** The margin letters stand in, before the icons. */
private val LetterMargin = 40.dp
