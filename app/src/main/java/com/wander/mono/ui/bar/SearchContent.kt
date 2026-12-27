package com.wander.mono.ui.bar

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.data.settings.IconMode
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.rememberMonoHaptics
import com.wander.mono.ui.drawer.DrawerSearch

/** The search field's text and what it does. */
class BarSearch(
    val state: DrawerSearch,
    val query: String,
    val onQueryChange: (String) -> Unit,
    /** The keyboard's action key: opens the top result. */
    val onSubmit: () -> Unit,
    /** A tap on the field while it is only a hint. */
    val onStart: () -> Unit,
)

/** The app chosen for the bar's button instead of search, if any, and what its presses do. */
class BarButton(
    val app: LaunchableApp?,
    val icons: AppIcons,
    val onLaunch: (LaunchableApp) -> Unit,
    val onChoose: () -> Unit,
)

/**
 * The field as a search field: a magnifier alone while it is a round button, the hint coming in with
 * the room, and the field itself once typing starts. On home a chosen app's icon stands in the
 * magnifier's place ([button]) and opens it; a long press chooses. Over the drawer the list's options
 * wait at the end ([options]).
 */
@Composable
internal fun SearchContent(
    search: BarSearch,
    button: BarButton,
    pose: () -> BarPose,
    inDrawer: Boolean,
    options: @Composable () -> Unit,
) {
    val typing = search.state.isOpen
    val app = button.app?.takeIf { !inDrawer && !typing }
    val haptics = rememberMonoHaptics()
    val label = stringResource(R.string.home_button_search)
    val choose = {
        haptics.longPress()
        button.onChoose()
    }
    Box(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxSize()
                .then(
                    if (typing) {
                        Modifier
                    } else {
                        Modifier
                            .combinedClickable(
                                onClick = search.onStart,
                                onLongClickLabel = stringResource(R.string.home_button_choose),
                                onLongClick = choose.takeIf { !inDrawer },
                            )
                            .semantics { contentDescription = label }
                    },
                )
                .padding(start = GLYPH_INSET, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(R.drawable.sym_search),
                contentDescription = null,
                modifier = Modifier.graphicsLayer { alpha = if (app != null) hintAlpha(pose(), ofApp = true) else 1f },
            )
            if (typing) {
                SearchInput(search, Modifier.weight(1f))
            } else {
                Text(
                    stringResource(R.string.bar_search_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.weight(1f).graphicsLayer { alpha = hintAlpha(pose(), ofApp = false) },
                )
            }
            when {
                typing && search.query.isNotEmpty() -> IconButton({ search.onQueryChange("") }) {
                    Icon(painterResource(R.drawable.sym_close), stringResource(R.string.bar_clear))
                }
                inDrawer && !typing -> options()
            }
        }
        if (app != null) {
            AppButton(app, button, choose, Modifier.graphicsLayer { alpha = 1f - hintAlpha(pose(), ofApp = true) })
        }
    }
}

/** How much of the hint shows: as much as the field has room beyond its round button. */
private fun hintAlpha(pose: BarPose, ofApp: Boolean): Float {
    // The chosen app keeps its place on home even with nothing live; only opening something moves it.
    val still = if (ofApp) 0f else 1f - pose.live
    return maxOf(pose.drawer, pose.expanded, pose.field, still).coerceIn(0f, 1f)
}

/** The chosen app over the magnifier: its icon, or its initial when icons are off. */
@Composable
private fun AppButton(app: LaunchableApp, button: BarButton, onChoose: () -> Unit, modifier: Modifier) {
    val label = stringResource(R.string.home_button_app, app.label)
    Box(
        modifier
            .padding(8.dp)
            .size(BUTTON_SIZE)
            .clip(CircleShape)
            .combinedClickable(
                onClick = { button.onLaunch(app) },
                onLongClickLabel = stringResource(R.string.home_button_choose),
                onLongClick = onChoose,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (button.icons.mode == IconMode.TextOnly) {
            Text(app.label.take(1).uppercase(), style = MaterialTheme.typography.titleLarge)
        } else {
            AppIcon(app.key, button.icons, size = BUTTON_ICON)
        }
    }
}

/** The text being searched, one line; the keyboard's Go key opens the top result. */
@Composable
private fun SearchInput(search: BarSearch, modifier: Modifier) {
    BarInput(
        value = search.query,
        onValueChange = search.onQueryChange,
        hint = stringResource(R.string.drawer_search_hint),
        modifier = modifier.focusRequester(search.state.focus),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(onGo = { search.onSubmit() }),
    )
}

/** So the magnifier sits in the middle of the round button the field is at rest. */
private val GLYPH_INSET = 20.dp
private val BUTTON_SIZE = 48.dp
private val BUTTON_ICON = 40.dp
