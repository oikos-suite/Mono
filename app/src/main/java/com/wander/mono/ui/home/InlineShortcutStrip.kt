package com.wander.mono.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.data.settings.IconMode
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.Unfold
import com.wander.mono.ui.sheet.ShortcutRow

/**
 * [app]'s shortcuts unfolded under its favourite by a swipe right: small chips in a row that
 * scrolls sideways, lined up with the favourite's name and growing out from under it on the motion
 * scheme. A tap launches one, through the app lock; TalkBack hears the row as a pane.
 */
@Composable
internal fun InlineShortcutStrip(
    inline: InlineShortcuts,
    app: LaunchableApp,
    icons: AppIcons,
    metrics: FavoriteRowMetrics,
) {
    val start = metrics.labelStart(icons.mode != IconMode.TextOnly)
    val pane = stringResource(R.string.inline_shortcuts_label, app.label)
    Unfold(inline.isOpen(app.key)) {
        ShortcutRow(
            app = app.key,
            shortcuts = inline.shortcutsOf(app.key),
            icons = icons,
            loadIcon = { shortcut, sizePx -> inline.model.icon(shortcut, sizePx) },
            onShortcut = inline.model::launch,
            modifier = Modifier
                .padding(top = StripTop, bottom = StripGap)
                .semantics { paneTitle = pane },
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentPadding = PaddingValues(start = start, end = FavoriteRowInset),
        )
    }
}

private val StripTop = 4.dp

/** The room under the chips before the next row. */
private val StripGap = 10.dp
