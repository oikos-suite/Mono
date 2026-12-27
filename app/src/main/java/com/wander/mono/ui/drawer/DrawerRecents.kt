package com.wander.mono.ui.drawer

import com.wander.mono.data.RecentSearch

/** The remembered searches and what the list of them does: use one again, forget one, or all. */
class DrawerRecents(
    val searches: List<RecentSearch>,
    val onUse: (String) -> Unit,
    val onForget: (RecentSearch) -> Unit,
    val onForgetAll: () -> Unit,
)
