package com.wander.mono.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.core.notifications.NotificationPreview
import com.wander.mono.ui.components.PreviewLine
import com.wander.mono.ui.components.previewText
import com.wander.mono.ui.theme.isLargeFontScale
import com.wander.mono.ui.theme.secondaryTextColor
import kotlinx.coroutines.launch

/**
 * The latest notification under its favourite, Niagara style: one small [PreviewLine] tucked under
 * the name. Tap expands it to "title · text" on two lines, its conversations and actions, and Reply
 * when the notification takes text, which is typed on the bar (swiping its favourite right expands it
 * too); a sideways swipe dismisses it (when the shade would let it). Hidden content only says there
 * is something new. For TalkBack the swipe is a Dismiss action and opening an Open action on the text,
 * the focusable node.
 */
@Composable
fun NotificationPreviewRow(
    row: NotificationRow,
    modifier: Modifier = Modifier,
    previews: NotificationPreviewViewModel = viewModel(),
) {
    val replying by previews.replying.collectAsStateWithLifecycle()
    val expandedKey by previews.expanded.collectAsStateWithLifecycle()
    val answering = replying == row.key
    val showsMore = expandedKey == row.key
    val scope = rememberCoroutineScope()
    // The bar takes back first while it holds a reply (spec 8).
    BackHandler(enabled = showsMore && !answering) { previews.setExpanded(row, open = false) }

    // A newer notification starts with a fresh swipe state, even when the last one was swiped away.
    // Only the state is keyed: the content stays, and updates in place.
    val swipe = key(row.preview.key) { rememberSwipeToDismissBoxState() }
    val dismissLabel = stringResource(R.string.preview_dismiss)
    val openLabel = stringResource(R.string.preview_open)
    val actions = buildList {
        add(CustomAccessibilityAction(openLabel) { previews.open(row).let { true } })
        if (row.preview.isClearable) add(CustomAccessibilityAction(dismissLabel) { previews.dismiss(row) })
    }
    // Pulled up by the favourite's own bottom padding, the line sits right under the name.
    val tuck = favoriteRowMetrics(LocalRowDensity.current).verticalPadding
    SwipeToDismissBox(
        state = swipe,
        backgroundContent = {},
        modifier = modifier.tuckUp(tuck).inViewWhile(answering),
        gesturesEnabled = row.preview.isClearable && !answering,
        onDismiss = { if (!previews.dismiss(row)) scope.launch { swipe.reset() } },
    ) {
        PreviewContent(
            preview = row.preview,
            answering = answering,
            showsMore = showsMore,
            actions = actions,
            onToggleMore = { previews.setExpanded(row, open = !showsMore) },
            onReply = { previews.setReplying(row, open = true) },
        ) {
            PreviewExpanded(
                expansion = row.preview.expansion,
                onOpen = { previews.open(row, it) },
                onAction = previews::fire,
                onMarkRead = { previews.markRead(row) },
                onMute = { previews.mute(row) },
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun PreviewContent(
    preview: NotificationPreview,
    answering: Boolean,
    showsMore: Boolean,
    actions: List<CustomAccessibilityAction>,
    onToggleMore: () -> Unit,
    onReply: () -> Unit,
    more: @Composable () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val open = showsMore || answering
    val toggleLabel = stringResource(if (showsMore) R.string.preview_collapse else R.string.preview_expand)
    val toggle = Modifier
        .clip(MaterialTheme.shapes.small)
        .clickable(onClickLabel = toggleLabel, onClick = onToggleMore)
        .semantics { customActions = actions }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = if (open) 8.dp else 4.dp)
            .animateContentSize(motion.defaultSpatialSpec()),
    ) {
        if (open) {
            PreviewHeadline(preview, answering, onReply, toggle)
        } else {
            ProvideTextStyle(TextStyle().onWallpaper()) {
                PreviewLine(preview, toggle.fillMaxWidth().padding(vertical = 2.dp))
            }
        }
        AnimatedVisibility(
            visible = showsMore,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
            exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        ) {
            more()
        }
    }
}

/** The open preview's "title · text" on up to two lines, with Reply beside it (under it at large font scales). */
@Composable
private fun PreviewHeadline(
    preview: NotificationPreview,
    answering: Boolean,
    onReply: () -> Unit,
    toggle: Modifier,
) {
    val stacked = isLargeFontScale()
    Column {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                previewText(preview),
                style = MaterialTheme.typography.bodyMedium.onWallpaper(),
                color = secondaryTextColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = MIN_TOUCH)
                    .then(toggle)
                    .wrapContentHeight(Alignment.CenterVertically)
                    .padding(vertical = 4.dp),
            )
            if (!stacked) ReplyButton(preview, answering, onReply)
        }
        if (stacked) ReplyButton(preview, answering, onReply, Modifier.align(Alignment.End))
    }
}

@Composable
private fun ReplyButton(
    preview: NotificationPreview,
    answering: Boolean,
    onReply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reply = preview.reply?.takeIf { !answering } ?: return
    TextButton(onClick = onReply, modifier = modifier) {
        Text(reply.label.ifBlank { stringResource(R.string.preview_reply) })
    }
}

/** Moves the row up by [by], giving the space back, so it reads as part of the row above. */
private fun Modifier.tuckUp(by: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val pull = by.roundToPx().coerceAtMost(placeable.height)
    layout(placeable.width, placeable.height - pull) { placeable.place(0, -pull) }
}

private val MIN_TOUCH = 48.dp
