package com.wander.mono.ui.drawer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.data.RecentSearch
import com.wander.mono.ui.home.onWallpaper
import com.wander.mono.ui.theme.schemeAnimateItem

/**
 * The remembered searches while the bar's field is still empty, newest first, resting on the bar as the
 * results that follow do. Tapping one types it again; its cross forgets it, and the last row forgets
 * them all.
 */
@Composable
internal fun RecentSearchList(recents: DrawerRecents, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom,
    ) {
        item(key = "title") {
            Text(
                stringResource(R.string.search_recent),
                style = MaterialTheme.typography.titleSmall.onWallpaper(),
                color = MaterialTheme.colorScheme.primary,
                modifier = schemeAnimateItem()
                    .padding(start = 32.dp, top = 16.dp, bottom = 8.dp)
                    .semantics { heading() },
            )
        }
        items(recents.searches, key = { "${it.hitKey}\n${it.query}" }) { search ->
            RecentRow(search, recents.onUse, recents.onForget, schemeAnimateItem())
        }
        item(key = "forget") {
            TextButton(recents.onForgetAll, schemeAnimateItem().padding(start = 20.dp, bottom = 8.dp)) {
                Text(stringResource(R.string.search_recent_forget_all))
            }
        }
    }
}

@Composable
private fun RecentRow(
    search: RecentSearch,
    onUse: (String) -> Unit,
    onForget: (RecentSearch) -> Unit,
    modifier: Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable { onUse(search.query) }
            .heightIn(min = 52.dp)
            .padding(start = 16.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.sym_history),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            search.query,
            style = MaterialTheme.typography.bodyLarge.onWallpaper(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton({ onForget(search) }) {
            Icon(
                painterResource(R.drawable.sym_close),
                stringResource(R.string.search_recent_forget, search.query),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
