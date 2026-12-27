package com.wander.mono.ui.drawer

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.home.onWallpaper

/** What the drawer is picking an app for ([hint]), over its list. */
@Composable
internal fun PickHint(@StringRes hint: Int) {
    Text(
        stringResource(hint),
        style = MaterialTheme.typography.titleMedium.onWallpaper(),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
    )
}
