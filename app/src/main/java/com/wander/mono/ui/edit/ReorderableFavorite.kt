package com.wander.mono.ui.edit

import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import com.wander.mono.R
import com.wander.mono.core.apps.LaunchSource
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.PressMorph
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.rememberMonoHaptics
import com.wander.mono.ui.components.rememberRowAccent
import com.wander.mono.ui.home.FavoriteRow
import com.wander.mono.ui.home.FavoriteRowMetrics
import com.wander.mono.ui.home.HomeCardCorner
import com.wander.mono.ui.home.HomeRow
import com.wander.mono.ui.home.InlineShortcutStrip
import com.wander.mono.ui.home.InlineShortcuts
import com.wander.mono.ui.home.LocalRowDensity
import com.wander.mono.ui.home.favoriteRowMetrics
import com.wander.mono.ui.home.rememberLaunchOrigin

/**
 * A favourite on home, in or out of edit mode, with what opens under it: its shortcuts and its messages.
 * The gestures live here, around both looks, so a hold-and-drag that starts edit mode carries on as the
 * row turns into its edit form. [siblings] are the movable rows' keys (favourites and, in edit mode,
 * widgets) in shown order: what a drag moves among. A sideways drag moves the row with the finger
 * ([RowSwipe]): to the right it unfolds the [inline] shortcuts or, with none, the messages; to the left it
 * runs [swipeLeft], what the user chose, shown behind the row as it moves. [messagesOpen] shows the
 * messages under the row; [onMessages] is null when it has none. [overLimit] dims it: today's time in
 * the app is past its daily limit.
 */
@Composable
internal fun ReorderableFavorite(
    row: HomeRow.App,
    icons: AppIcons,
    siblings: List<String>,
    rows: List<HomeRow>,
    editing: HomeEditing,
    onLaunch: (LaunchSource?) -> Unit,
    onLongPress: () -> Unit,
    onAppInfo: () -> Unit,
    messagesOpen: Boolean,
    onMessages: (() -> Unit)?,
    inline: InlineShortcuts,
    modifier: Modifier = Modifier,
    metrics: FavoriteRowMetrics = favoriteRowMetrics(LocalRowDensity.current),
    swipeLeft: SwipeLeft? = null,
    overLimit: Boolean = false,
    messages: @Composable () -> Unit = {},
) {
    val haptics = rememberMonoHaptics()
    val swipe = rememberRowSwipe()
    val interactions = remember { MutableInteractionSource() }
    // With "Tint rows with app colour", the press ripples in the app's colour; else the theme's.
    val accent = rememberRowAccent(row.app.key, icons, metrics.iconSize)
    val reorder = editing.reorder
    val lifted = reorder.dragging == row.key
    val settle = rememberDropSettle()
    val settleSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    // The app's window grows out of this row (spec 7.4.4).
    val origin = rememberLaunchOrigin()
    val launch = { onLaunch(origin.source()) }
    val actions = FavoriteActions(launch, onLongPress, onAppInfo, messagesOpen, onMessages, swipeLeft, inline)
    val sides = buildSet {
        if (onMessages != null || inline.shortcutsOf(row.app.key).isNotEmpty()) add(SwipeSide.Right)
        if (swipeLeft != null) add(SwipeSide.Left)
    }
    val callbacks = rememberUpdatedState(
        FavoriteGestureCallbacks(
            editing = editing.active,
            onTap = launch,
            onSwipe = { dx -> swipe.dragBy(dx, sides) },
            onSwipeEnd = { velocity ->
                when (swipe.release(velocity, sides)) {
                    SwipeSide.Right -> if (!inline.toggle(row.app.key)) onMessages?.invoke()
                    SwipeSide.Left -> swipeLeft?.run?.invoke()
                    null -> Unit
                }
            },
            onHeld = { haptics.longPress() },
            onHold = onLongPress,
            onHoldCancelled = editing.onHoldCancelled,
            onLift = {
                if (!editing.active) editing.onEnter()
                reorder.start(row.key, siblings)
            },
            onDrag = { dy -> if (reorder.dragBy(dy)) haptics.segment() },
            onDrop = {
                if (reorder.dragging == row.key) {
                    haptics.gestureEnd()
                    settle.release(reorder.displacement, settleSpec)
                    editing.drop(rows)
                }
            },
        ),
    )
    // Lift and list placement on the root, so what opens under the row moves with it.
    Column(Modifier.reorderLift(lifted, reorder, settle).then(modifier).then(inline.insideTouch(row.app.key))) {
        Box(
            Modifier
                .then(origin.modifier)
                .favoriteSemantics(row, siblings, rows, editing, actions)
                .pointerInput(row.key) { detectFavoriteGestures(interactions, callbacks) },
        ) {
            if (editing.active) {
                EditFavoriteRow(
                    row = row,
                    icons = icons,
                    toggles = editing.toggles[row.app.key].orEmpty(),
                    lifted = lifted,
                    place = EditPlace.of(row.key, siblings),
                    onRemove = { editing.onRemove(row.app.key) },
                    onSetLiveRow = editing.onSetLiveRow,
                    handle = Modifier.pointerInput(row.key) { detectHandleDrag(callbacks) },
                )
            } else {
                swipeLeft?.let { SwipeLeftHint(it, { swipe.hint }, Modifier.matchParentSize()) }
                FavoriteRow(
                    row,
                    icons,
                    metrics,
                    messagesOpen = messagesOpen,
                    onToggleMessages = { onMessages?.invoke() },
                    modifier = Modifier
                        .graphicsLayer { translationX = swipe.offset }
                        .expressivePress(interactions, PressMorph.squarer(HomeCardCorner))
                        .indication(interactions, ripple(color = accent ?: Color.Unspecified)),
                    overLimit = overLimit,
                )
            }
        }
        InlineShortcutStrip(inline, row.app, icons, metrics)
        messages()
    }
}

/**
 * Outside edit mode the row is one button (open, options) offering App info, its shortcuts and
 * messages (the swipe right), the swipe left's action and the moves among the favourites as custom
 * actions, so TalkBack can reorder without entering edit mode. In edit mode its buttons and
 * switches stay separate nodes, and the row offers TalkBack the moves a drag does, among
 * favourites and widgets alike.
 */
@Composable
private fun Modifier.favoriteSemantics(
    row: HomeRow.App,
    siblings: List<String>,
    rows: List<HomeRow>,
    editing: HomeEditing,
    actions: FavoriteActions,
): Modifier {
    if (editing.active) return moveSemantics(row.key, siblings, rows, editing)
    val openLabel = stringResource(R.string.action_open)
    val optionsLabel = stringResource(R.string.action_app_options)
    val moveUp = stringResource(R.string.sheet_move_up)
    val moveDown = stringResource(R.string.sheet_move_down)
    val appInfo = stringResource(R.string.sheet_app_info)
    val messagesLabel = stringResource(
        if (actions.messagesOpen) R.string.favorite_hide_notifications else R.string.favorite_show_notifications,
    )
    val shortcutsOpen = actions.inline.isOpen(row.app.key)
    val shortcutsLabel =
        stringResource(if (shortcutsOpen) R.string.favorite_hide_shortcuts else R.string.favorite_show_shortcuts)
    val favorites = rows.filterIsInstance<HomeRow.App>()
    val index = favorites.indexOfFirst { it.key == row.key }
    val key = row.app.key
    return semantics(mergeDescendants = true) {
        onClick(openLabel) { actions.onLaunch().let { true } }
        onLongClick(optionsLabel) { actions.onLongPress().let { true } }
        customActions = buildList {
            add(CustomAccessibilityAction(appInfo) { actions.onAppInfo().let { true } })
            if (actions.inline.shortcutsOf(key).isNotEmpty()) {
                add(CustomAccessibilityAction(shortcutsLabel) { actions.inline.toggle(key) })
            }
            actions.onMessages?.let { toggle ->
                add(CustomAccessibilityAction(messagesLabel) { toggle().let { true } })
            }
            actions.swipeLeft?.let { swipe -> add(CustomAccessibilityAction(swipe.label) { swipe.run().let { true } }) }
            if (index > 0) add(CustomAccessibilityAction(moveUp) { editing.onMove(key, -1).let { true } })
            if (index in 0 until favorites.lastIndex) {
                add(CustomAccessibilityAction(moveDown) { editing.onMove(key, 1).let { true } })
            }
        }
    }
}

/** What TalkBack can do with a favourite outside edit mode. */
private class FavoriteActions(
    val onLaunch: () -> Unit,
    val onLongPress: () -> Unit,
    val onAppInfo: () -> Unit,
    val messagesOpen: Boolean,
    val onMessages: (() -> Unit)?,
    val swipeLeft: SwipeLeft?,
    val inline: InlineShortcuts,
)
