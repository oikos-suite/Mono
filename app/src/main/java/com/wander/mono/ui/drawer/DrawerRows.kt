package com.wander.mono.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.data.settings.IconMode
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.AppLabel
import com.wander.mono.ui.components.PreviewLine
import com.wander.mono.ui.components.besidePreview
import com.wander.mono.ui.components.rememberRowAccent
import com.wander.mono.ui.components.sheet.iconOrigin

/**
 * An app in the drawer or in search results: icon and name, with what search matched in [name]
 * highlighted, and under it a [note] or else its latest notification, on one line. Tap opens,
 * long-press shows options. A new app ends in a small tertiary dot; an archived one is greyed with a
 * cloud, and opening it has the system restore it first.
 */
@Composable
fun DrawerAppRow(
    entry: DrawerEntry,
    icons: AppIcons,
    onLaunch: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
    name: AnnotatedString = AnnotatedString(entry.app.label),
) {
    // A hint of the app's own colour in its press, when rows are tinted; none to fetch in text-only mode.
    val accent = rememberRowAccent(entry.app.key.takeIf { icons.mode != IconMode.TextOnly }, icons, RowIcon)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = MIN_ROW_HEIGHT)
            .rowPress(
                onClickLabel = stringResource(R.string.action_open),
                onClick = onLaunch,
                onLongClickLabel = stringResource(R.string.action_app_options),
                onLongClick = onLongPress,
                accent = accent,
            )
            .padding(horizontal = RowInset, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val archived = entry.app.archived
        val dim = Modifier.alpha(if (archived) ARCHIVED_ALPHA else 1f)
        AppIcon(entry.app.key, icons, dim.iconOrigin(entry.app.key), size = RowIcon)
        Column(dim.weight(1f, fill = false)) {
            val preview = entry.preview.takeIf { note == null }
            AppLabel(entry.app, entry.badge.besidePreview(preview != null), style = rowTitleStyle(), name = name)
            if (note != null) RowDetail(note)
            // Part of the row: a tap still opens the app, not the notification.
            preview?.let { PreviewLine(it) }
        }
        if (archived) {
            Icon(
                painterResource(R.drawable.sym_archive),
                contentDescription = stringResource(R.string.state_archived),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        if (entry.fresh && note == null) FreshDot()
    }
}

/** What a row says under its name, on one line. */
@Composable
internal fun RowDetail(text: String) {
    Text(
        text,
        style = rowDetailStyle(),
        color = rowDetailColor(),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The dot after a new app's name: tertiary, so it never reads as the notification dot. */
@Composable
private fun FreshDot() {
    val spoken = stringResource(R.string.state_new_app)
    Box(
        Modifier
            .size(8.dp)
            .background(MaterialTheme.colorScheme.tertiary, CircleShape)
            .semantics { contentDescription = spoken },
    )
}

/**
 * A shortcut search result: its own icon badged with its app's, its label, and the app it belongs to
 * underneath.
 */
@Composable
fun ShortcutRow(
    hit: SearchHit.Shortcut,
    icons: AppIcons,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The colour the row sits on, cut around the badge.
    val scheme = MaterialTheme.colorScheme
    val ring = if (LocalTopHit.current) scheme.secondaryContainer else scheme.surface
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = MIN_ROW_HEIGHT)
            .rowPress(onClickLabel = stringResource(R.string.action_open), onClick = onLaunch)
            .unreadState(hit.badge)
            .padding(horizontal = RowInset, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShortcutIcon(hit, icons, size = RowIcon, ring = ring)
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    rememberHighlighted(hit.label, hit.matched),
                    style = rowTitleStyle(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                ShortcutBadge(hit.badge)
            }
            RowDetail(hit.owner?.label ?: hit.shortcut.packageName)
        }
    }
}

/** How much of an archived app's icon and name shows: greyed, but still legible. */
private const val ARCHIVED_ALPHA = 0.5f
