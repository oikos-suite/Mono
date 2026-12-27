package com.wander.mono.ui.components

import androidx.annotation.DrawableRes

/**
 * One button of a connected group: its [label], or its [icon] with the label read out. [main] is the
 * one the group is for, on the primary colour; [weight] its share of the width at rest, [corner] its
 * corners at rest as a share of its height when they say something of their own (playing or paused).
 */
class ConnectedAction(
    val label: String,
    @param:DrawableRes val icon: Int? = null,
    val main: Boolean = false,
    val weight: Float = 1f,
    val corner: Float? = null,
    val onClick: () -> Unit,
)
