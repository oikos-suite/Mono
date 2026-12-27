package com.wander.mono.ui.drawer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.wander.mono.R
import com.wander.mono.ui.components.AppIcons

/** Over locked search results: confirm the screen lock to search hidden apps too. */
@Composable
internal fun UnlockHiddenRow(icons: AppIcons, onUnlock: () -> Unit, modifier: Modifier = Modifier) {
    SymbolRow(
        symbol = R.drawable.sym_visibility,
        title = stringResource(R.string.drawer_unlock_hidden),
        subtitle = null,
        clickLabel = R.string.drawer_unlock,
        icons = icons,
        onClick = onUnlock,
        modifier = modifier,
    )
}
