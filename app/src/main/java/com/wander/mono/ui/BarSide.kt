package com.wander.mono.ui

/** Which bar this is: the only one, over home and the drawer alike, or one of the wide layout's two. */
enum class BarSide {
    Whole,

    /** Under home's pane: what is going on, a reply, edit mode's tools. The search is the panel's. */
    Home,

    /** Under the drawer's pane: the search field. */
    Panel,
}
