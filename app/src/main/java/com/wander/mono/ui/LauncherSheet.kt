package com.wander.mono.ui

/** The launcher's own sheets, one at a time: opening one from another slides the first away under it. */
enum class LauncherSheet {
    /** Home's options, from an empty spot, or the bar's quiet mode. */
    Home,

    /** The clock's face, from a long press on it. */
    Clock,

    /** The player, from a long press on it. */
    Music,

    /** What the bar's round button opens, from a long press on it. */
    BarButton,

    /** How long quiet mode lasts, from its switch in settings. */
    Quiet,
}
