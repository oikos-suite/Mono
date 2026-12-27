package com.wander.mono.ui.home

import com.wander.mono.core.quiet.QuietState
import com.wander.mono.ui.components.AppBadge

/**
 * Home in quiet mode: only the quiet favourites, without badges or messages. Every other row (widgets,
 * prompts, and any added later) is left out; what helps with what the user is doing stays on the bar.
 */
internal fun quietHomeRows(rows: List<HomeRow>, quiet: QuietState): List<HomeRow> {
    if (!quiet.enabled) return rows
    return rows.filterIsInstance<HomeRow.App>()
        .filter { it.app.key in quiet.apps }
        .map { it.copy(badge = AppBadge.None, preview = null) }
}
