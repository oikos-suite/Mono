package com.wander.mono.ui.components.sheet

import androidx.annotation.DrawableRes

/**
 * One of the few things a sheet is mostly opened for: a symbol and a short [label], [spoken] being what
 * it does in full. The [main] one stands on the accent.
 */
class SheetTile(
    @param:DrawableRes val symbol: Int,
    val label: String,
    val spoken: String = label,
    val main: Boolean = false,
    val onClick: () -> Unit,
)
