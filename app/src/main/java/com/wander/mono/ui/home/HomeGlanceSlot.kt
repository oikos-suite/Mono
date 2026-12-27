package com.wander.mono.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.wander.mono.R

/**
 * The head of home in its column, above the list or, [shell] reachable, below it. A long press on the
 * clock opens its options; elsewhere on the header it is home's own (home options), so TalkBack gets that
 * here as a named action. [onPlaced] reports where it sits, for the scrim.
 */
@Composable
internal fun HomeGlanceSlot(
    glance: Glance,
    touch: GlanceTouch,
    shell: HomeShell,
    compact: Boolean,
    gutter: Dp,
    hero: () -> Float,
    onPlaced: (LayoutCoordinates) -> Unit,
    onHomeOptions: () -> Unit,
) {
    val optionsLabel = stringResource(R.string.action_home_options)
    GlanceHeader(
        glance,
        touch,
        gutter,
        compact = compact,
        reachable = shell.reachable,
        simple = shell.simple,
        hero = hero,
        modifier = Modifier
            .onGloballyPositioned(onPlaced)
            .semantics {
                onLongClick(optionsLabel) {
                    onHomeOptions()
                    true
                }
            },
    )
}
