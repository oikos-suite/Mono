package com.wander.mono.ui.bar

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.FollowDrag
import com.wander.mono.ui.components.readableColumn
import com.wander.mono.ui.home.AppPreview
import kotlin.coroutines.cancellation.CancellationException

/** Where the bar is: how far the drawer behind it is up, and what a drag on it pulls. */
class BarPlace(
    /** 0 to 1, read as the bar is laid out. */
    val drawer: () -> Float,
    val inDrawer: Boolean,
    val pull: FollowDrag,
    /** Something lies over home (settings, a sheet), so back is not the bar's. */
    val covered: Boolean = false,
    /** The live part has the bar to itself whatever goes on: beside the wide layout's own search panel. */
    val liveOnly: Boolean = false,
    /** First-run setup's card stands where the bar goes: it comes up once that is done. */
    val away: Boolean = false,
)

/** The user's choices for the player: whether it opens in full by itself, and whether a swipe skips. */
data class BarMusic(val opensInFull: Boolean = false, val swipeToSkip: Boolean = true)

/**
 * Mono's one bar, under the thumb, at the same place on home and over the drawer. It is whatever the
 * moment needs: what is going on (the player, a timer, the next turn, quiet mode) beside a round
 * button, a search field, a reply, edit mode's tools. [pages] is what is going on, [field] what the
 * rest is for; the two trade their room as the drawer rises ([BarPlace.drawer]), as the live part is
 * pulled open ([state]) and as the field takes the whole bar. It rides up on the keyboard.
 */
@Composable
fun LauncherBar(
    pages: List<BarPage>,
    state: BarState,
    field: BarField,
    place: BarPlace,
    bar: BarViewModel,
    search: BarSearch,
    button: BarButton,
    editing: BarEditing,
    onReply: (AppPreview, String) -> Boolean,
    onOptions: (BarPage) -> Unit,
    music: BarMusic,
    modifier: Modifier = Modifier,
    listOptions: @Composable () -> Unit = {},
) {
    FollowPages(pages, state, music.opensInFull)
    val page = pages.firstOrNull { it.key == state.page } ?: pages.firstOrNull()
    val pose = rememberBarPose(
        state = state,
        live = page != null,
        whole = field !is BarField.Search || search.state.isOpen,
        alone = place.liveOnly && button.app == null || pages.size == 1 && !pages.first().expands && !place.inDrawer,
        drawer = place.drawer,
    )
    PredictiveBackHandler(enabled = state.isOpen && !place.covered) { events ->
        try {
            events.collect { state.back(it.progress) }
            state.close()
        } catch (_: CancellationException) {
            state.open()
        }
    }
    // What was going on stays on the bar while it leaves, and is gone once it has.
    val left by remember(pose) { derivedStateOf { pose().live <= 0f } }
    val shown = rememberLastShown(page).takeUnless { page == null && left }
    Box(
        modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .readableColumn()
            .padding(start = 12.dp, end = 12.dp, bottom = BarMargin),
    ) {
        BarFrameLayout(
            pose = pose,
            live = shown?.let { last ->
                {
                    LivePart(
                        page = last,
                        pages = pages,
                        state = state,
                        pose = pose,
                        bar = bar,
                        inDrawer = place.inDrawer,
                        touches = LiveTouches(place.pull, onOptions, music.swipeToSkip),
                    )
                }
            },
        ) {
            FieldPart(
                field = field,
                pose = pose,
                pull = place.pull,
                search = { SearchContent(search, button, pose, place.inDrawer, listOptions) },
                reply = { row -> ReplyContent(row, button.icons) { onReply(row, it) } },
                edit = { EditContent(editing) },
            )
        }
    }
}

/**
 * Keeps the page shown up with what goes on: what has just started takes the bar, the player in full
 * when the user has it open by itself, and a page left open with nothing to open closes.
 */
@Composable
private fun FollowPages(pages: List<BarPage>, state: BarState, opensMusic: Boolean) {
    var before by remember { mutableStateOf<List<BarPage>?>(null) }
    LaunchedEffect(pages) {
        val known = before
        state.show(pageAfter(state.page, known.orEmpty(), pages))
        before = pages
        val shown = pages.firstOrNull { it.key == state.page }
        val justStarted = known != null && known.none { it.key == shown?.key }
        when {
            shown?.expands != true -> if (state.isOpen) state.close()
            opensMusic && justStarted && shown is BarPage.Music -> state.open()
        }
    }
}

/** The bar's pose, each part on the default spatial spring but the drawer and the pull, which are fingers. */
@Composable
private fun rememberBarPose(
    state: BarState,
    live: Boolean,
    whole: Boolean,
    alone: Boolean,
    drawer: () -> Float,
): () -> BarPose {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val shown = animateFloatAsState(if (live) 1f else 0f, spec, label = "bar-live")
    val field = animateFloatAsState(if (whole) 1f else 0f, spec, label = "bar-field")
    val own = animateFloatAsState(if (alone) 1f else 0f, spec, label = "bar-alone")
    return remember(state, drawer) {
        { BarPose(shown.value, drawer(), state.expansion, field.value, own.value) }
    }
}

/** [page], or while it leaves, the last one shown. */
@Composable
private fun rememberLastShown(page: BarPage?): BarPage? {
    val last = remember { mutableStateOf(page) }
    SideEffect { if (page != null) last.value = page }
    return page ?: last.value
}
