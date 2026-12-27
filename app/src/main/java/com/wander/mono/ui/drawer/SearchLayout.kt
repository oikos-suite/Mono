package com.wander.mono.ui.drawer

import androidx.annotation.StringRes
import com.wander.mono.R

/** The kinds of result search groups under their own label, in the order search ranks them. */
internal enum class ResultKind(@StringRes val label: Int) {
    Apps(R.string.search_section_apps),
    Shortcuts(R.string.search_section_shortcuts),
    HandOff(R.string.search_section_hand_off),
    Contacts(R.string.search_section_contacts),
    Notifications(R.string.search_section_notifications),
    Music(R.string.search_section_music),
    Settings(R.string.search_section_settings),
    Web(R.string.search_section_web),
    Other(R.string.search_section_other),
}

internal data class ResultGroup(val kind: ResultKind, val hits: List<SearchHit>)

/**
 * How the ranked results are laid out: the [top] hit on its own (what the keyboard's Go key opens), then
 * a [groups] per kind in the order its first hit was ranked, each keeping its hits' order; the other
 * apps come first, and only the best of them, so what else was found stays in sight.
 */
internal data class SearchLayout(val top: SearchHit?, val groups: List<ResultGroup>) {
    companion object {
        fun of(results: List<SearchHit>): SearchLayout {
            val groups = results.drop(1)
                .groupBy(::kindOf)
                .map { (kind, hits) -> ResultGroup(kind, if (kind == ResultKind.Apps) hits.take(MAX_APPS) else hits) }
                .sortedBy { it.kind != ResultKind.Apps }
            return SearchLayout(results.firstOrNull(), groups)
        }

        private fun kindOf(hit: SearchHit): ResultKind = when (hit) {
            is SearchHit.App -> ResultKind.Apps
            is SearchHit.Shortcut -> ResultKind.Shortcuts
            is SearchHit.Link, is SearchHit.ShareText, is SearchHit.Note -> ResultKind.HandOff
            is SearchHit.Person, is SearchHit.Dial -> ResultKind.Contacts
            is SearchHit.Notice -> ResultKind.Notifications
            is SearchHit.Track -> ResultKind.Music
            is SearchHit.Setting -> ResultKind.Settings
            is SearchHit.Web -> ResultKind.Web
            // A sum, or any other quick answer, is normally the top hit.
            else -> ResultKind.Other
        }

        /** Apps under the top one; one more letter finds any other. */
        const val MAX_APPS = 5
    }
}
