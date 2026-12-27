package com.wander.mono.ui.drawer

import com.wander.mono.core.apps.PrivateSpaceState

/**
 * The private space as a result for [query], under its [name]: from a few letters on when it shows in the
 * drawer, only for the whole name while it hides itself, as Android's own launchers do.
 */
internal fun privateSpaceHit(query: String, name: String, space: PrivateSpaceState): SearchHit.PrivateSpace? {
    val typed = AppSearch.normalize(query)
    val matched = AppSearch.rankMatched(query, listOf(name), label = { it }).firstOrNull()?.matched
    return when (space) {
        PrivateSpaceState.Absent -> null
        PrivateSpaceState.Hidden -> matched?.takeIf { typed == AppSearch.normalize(name) }
            ?.let { SearchHit.PrivateSpace(name, locked = true, hidden = true, it) }
        is PrivateSpaceState.Present -> matched?.takeIf { typed.length >= MIN_LETTERS }
            ?.let { SearchHit.PrivateSpace(name, space.locked, hidden = false, it) }
    }
}

/** Fewer than this is any app's beginning, not a way to the private space. */
private const val MIN_LETTERS = 3
