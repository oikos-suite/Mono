package com.wander.mono.ui.bar

import com.wander.mono.ui.home.AppPreview

/** What the bar's field is for right now. Anything but [Search] takes the whole bar. */
sealed interface BarField {
    /** Finds anything, or opens the app chosen for the button. */
    data object Search : BarField

    /** Answers [row]'s notification without leaving home. */
    data class Reply(val row: AppPreview) : BarField

    /** Edit mode's tools. */
    data object Edit : BarField
}
