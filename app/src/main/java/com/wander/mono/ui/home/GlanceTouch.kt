package com.wander.mono.ui.home

import androidx.compose.runtime.Stable

/** What a touch on the head of home does; none in the settings preview, where it is only a picture. */
@Stable
class GlanceTouch(val dayOpen: Boolean, val onToggleDay: () -> Unit, val onClockOptions: () -> Unit)
