package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.core.apps.PrivateSpaceState

/**
 * Android's private space: its lock, the way to it at the foot of the drawer, and a tile for it. Nothing at
 * all when there is none, or when it is hidden while locked: a trace here would give it away.
 */
@Composable
fun PrivateSpaceSection(links: SettingsLinks, space: PrivateSpaceViewModel = viewModel()) {
    val state = space.state.collectAsStateWithLifecycle().value as? PrivateSpaceState.Present ?: return
    SettingsGroup(R.string.drawer_private) {
        ActionRow(
            title = if (state.locked) R.string.drawer_private_unlock else R.string.drawer_private_lock,
            summary = if (state.locked) R.string.drawer_private_locked else R.string.settings_private_open_short,
            icon = if (state.locked) R.drawable.sym_lock else R.drawable.sym_lock_open,
            onClick = { space.setLocked(!state.locked) },
        )
        ActionRow(
            title = R.string.settings_private_go,
            summary = R.string.settings_private_go_short,
            icon = R.drawable.sym_apps,
            onClick = links.onPrivateSpace,
        )
        if (space.canAddTile) {
            ActionRow(
                title = R.string.settings_private_tile,
                summary = R.string.settings_private_tile_short,
                icon = R.drawable.sym_tune,
                value = stringResource(R.string.settings_private_tile_add),
                onClick = space::addTile,
            )
        }
    }
}
