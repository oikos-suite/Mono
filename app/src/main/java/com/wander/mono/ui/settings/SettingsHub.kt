package com.wander.mono.ui.settings

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.components.SegmentGap
import com.wander.mono.ui.components.groupedListItem

/**
 * The hub's content: its places as segmented cards, then Mono's version, which opens the licences of the
 * fonts it ships. [onOpen] gets the place and the bounds in the window of its row, for its page to grow out
 * of. [selected] is the page open beside it on a wide window, its strip filled.
 */
internal fun LazyListScope.settingsHub(
    onOpen: (SettingsCategory, Rect?) -> Unit,
    selected: SettingsCategory? = null,
) {
    SettingsCategory.groups.forEachIndexed { index, group ->
        item(key = "group:$index") {
            HubCard(group, onOpen, selected)
        }
    }
    item(key = "foot") { VersionFoot() }
}

@Composable
private fun HubCard(
    group: List<SettingsCategory>,
    onOpen: (SettingsCategory, Rect?) -> Unit,
    selected: SettingsCategory?,
) {
    Column(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(SegmentGap),
    ) {
        group.forEachIndexed { index, category ->
            val strip by animateColorAsState(
                if (category == selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "hub strip",
            )
            val isSelected = category == selected
            val place = remember { RowPlace() }
            SettingsCategoryRow(
                category,
                onClick = { onOpen(category, place.bounds()) },
                modifier = Modifier
                    .onPlaced { place.coordinates = it }
                    .groupedListItem(index, group.size, strip)
                    .then(if (selected == null) Modifier else Modifier.semantics { this.selected = isSelected }),
            )
        }
    }
}

/** Where a row of the hub is, asked only when it is touched. */
private class RowPlace {
    var coordinates: LayoutCoordinates? = null

    fun bounds(): Rect? = coordinates?.takeIf { it.isAttached }?.boundsInRoot()
}

@Composable
private fun VersionFoot() {
    var licences by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
        TextButton(onClick = { licences = true }) {
            Text(
                stringResource(R.string.settings_version_licences, rememberVersionName()),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (licences) LicencesSheet(onDismiss = { licences = false })
}

/** Mono's own version; its own package is always there to ask. */
@Composable
private fun rememberVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        val manager = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            manager.getPackageInfo(context.packageName, 0)
        }
        info.versionName.orEmpty()
    }
}
