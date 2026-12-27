package com.wander.mono.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import com.wander.mono.R
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.ui.components.AppBadge
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.ConnectedAction
import com.wander.mono.ui.components.ConnectedButtons
import com.wander.mono.ui.components.CountBadge
import com.wander.mono.ui.components.PressMorph
import com.wander.mono.ui.components.PreviewLine
import com.wander.mono.ui.components.Unfold
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.instantPress

/**
 * What came in while quiet mode was on, first on home: one line with the count, which a tap unfolds into
 * the apps that posted, each with its latest words. A tap on one opens its notification ([onOpen]), or the
 * app itself ([onLaunch]) when Mono shows none. Once home has shown it and stops (the user left, or the
 * screen went off), or the user is done with it, [onSeen] clears it.
 */
@Composable
fun DigestCard(
    row: DigestRow,
    icons: AppIcons,
    onOpen: (AppPreview) -> Unit,
    onLaunch: (LaunchableApp) -> Unit,
    onSeen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    LifecycleStartEffect(Unit) {
        // Leaving the composition while home is in view (scrolled away) is not having seen it go.
        onStopOrDispose { if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) onSeen() }
    }
    Column(
        modifier
            .fillMaxWidth()
            .padding(top = HomeCardMargin, bottom = 8.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(HomeCardCorner))
            .padding(8.dp),
    ) {
        val count = pluralStringResource(R.plurals.digest_count, row.count, row.count)
        DigestLine(
            minHeight = 56.dp,
            openLabel = stringResource(if (expanded) R.string.digest_collapse else R.string.digest_expand),
            onClick = { expanded = !expanded },
            modifier = Modifier.semantics { contentDescription = count },
        ) {
            Icon(painterResource(R.drawable.sym_quiet), null, tint = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.digest_title),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            CountBadge(AppBadge.Count(row.count))
        }
        Unfold(expanded) {
            Column {
                row.apps.forEach { app ->
                    key(app.key) {
                        val latest = row.previews.firstOrNull { it.app.key == app.key }
                        DigestApp(app, latest, icons) { if (latest != null) onOpen(latest) else onLaunch(app) }
                    }
                }
                ConnectedButtons(
                    listOf(ConnectedAction(stringResource(R.string.digest_clear), onClick = onSeen)),
                    Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun DigestApp(app: LaunchableApp, latest: AppPreview?, icons: AppIcons, onClick: () -> Unit) {
    DigestLine(minHeight = 52.dp, stringResource(R.string.action_open), onClick) {
        AppIcon(app.key, icons, size = DIGEST_ICON)
        Column(Modifier.weight(1f)) {
            Text(
                app.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            latest?.let { PreviewLine(it.preview) }
        }
    }
}

@Composable
private fun DigestLine(
    minHeight: Dp,
    openLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .expressivePress(interaction, PressMorph.squarer(LINE_CORNER))
            .instantPress(interaction)
            .clickable(interaction, ripple(), onClickLabel = openLabel, onClick = onClick)
            .then(modifier)
            .heightIn(min = minHeight)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

private val DIGEST_ICON = 36.dp
private val LINE_CORNER = 18.dp
