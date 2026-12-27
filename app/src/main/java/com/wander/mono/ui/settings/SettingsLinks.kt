package com.wander.mono.ui.settings

import com.wander.mono.ui.components.AppIcons

/**
 * What settings borrow from home: the apps' [icons], and the places outside their own pages that some of
 * their rows lead to (the sheet of the bar's round button, how long quiet mode lasts, the private space's
 * card in the drawer).
 */
class SettingsLinks(
    val icons: AppIcons,
    val onBarButton: () -> Unit,
    val onQuiet: () -> Unit,
    val onPrivateSpace: () -> Unit,
)
