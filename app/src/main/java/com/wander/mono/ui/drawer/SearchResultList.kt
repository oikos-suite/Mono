package com.wander.mono.ui.drawer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.contacts.ContactReach
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.SegmentOuter
import com.wander.mono.ui.theme.schemeAnimateItem

/**
 * The ranked results for a query, laid out by [SearchLayout] from the bottom up, the best hit closest to
 * the bar and the thumb: the top hit on a tonal card right on the bar (what the keyboard's Go key opens),
 * the other apps above it, then shortcuts, contacts, notifications, songs, settings and the web further
 * up, each group read top-down under its label, straight on the drawer's background. Only [settled]
 * results (built for the query typed now) may say there are none. With [onReach], contacts offer
 * to call, text or mail.
 */
@Composable
fun SearchResultList(
    results: List<SearchHit>,
    settled: Boolean,
    icons: AppIcons,
    onLaunchHit: (SearchHit) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onUnlockHidden: (() -> Unit)? = null,
    onReach: ((SearchHit.Person, ContactReach) -> Unit)? = null,
) {
    val layout = remember(results) { SearchLayout.of(results) }
    val listState = rememberLazyListState()
    // Keyed items would keep an old hit in view as new ones come in next to it; resting on the best
    // hit (item 0, at the bottom), stay there.
    LaunchedEffect(results) {
        if (listState.firstVisibleItemIndex == 0) listState.requestScrollToItem(0)
    }
    // Reversed: items are emitted from the bottom of the screen up, the best first.
    LazyColumn(
        modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding,
        reverseLayout = true,
        verticalArrangement = Arrangement.Bottom,
    ) {
        val top = layout.top
        if (top != null) {
            // One fixed key: a new top hit changes the card in place instead of two cards cross-fading.
            item(key = "top", contentType = "top") {
                TopHitCard(schemeAnimateItem()) {
                    ResultRow(top, icons, { onLaunchHit(top) }, onLongPress, onReach)
                }
            }
        } else if (settled) {
            item(key = "none") { GroupLabel(R.string.drawer_no_results, schemeAnimateItem()) }
        }
        layout.groups.forEach { group ->
            val hits = group.hits
            val count = hits.size
            // Emitted last hit first, so on screen the group reads top-down from its label.
            items(
                count,
                key = { hits[count - 1 - it].key },
                contentType = { hits[count - 1 - it]::class },
            ) { i ->
                val hit = hits[count - 1 - i]
                Box(schemeAnimateItem().padding(horizontal = ListMargin)) {
                    ResultRow(hit, icons, { onLaunchHit(hit) }, onLongPress, onReach)
                }
            }
            item(key = "label:${group.kind}", contentType = "label") {
                GroupLabel(group.kind.label, schemeAnimateItem())
            }
        }
        // Furthest from the thumb: a way to more results, never in the way of the ones found.
        if (onUnlockHidden != null) {
            item(key = "unlock-hidden") {
                UnlockHiddenRow(icons, onUnlockHidden, schemeAnimateItem().padding(horizontal = ListMargin))
            }
        }
    }
}

/** The card the top hit stands on, right over the bar. */
@Composable
private fun TopHitCard(modifier: Modifier, row: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(SegmentOuter),
        modifier = modifier.fillMaxWidth().padding(start = ListMargin, end = ListMargin, top = 6.dp),
    ) {
        OnCard {
            CompositionLocalProvider(LocalTopHit provides true) {
                Box(Modifier.heightIn(min = TOP_HEIGHT), contentAlignment = Alignment.CenterStart) { row() }
            }
        }
    }
}

private val TOP_HEIGHT = 72.dp
