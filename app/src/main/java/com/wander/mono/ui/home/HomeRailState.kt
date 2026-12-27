package com.wander.mono.ui.home

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.wander.mono.ui.drawer.RailLanding
import com.wander.mono.ui.drawer.RailScrub

/**
 * Home's own letter rail, Niagara's: a finger on home's edge ([scrub]) brings it out, and while the
 * finger holds a letter home shows that letter's apps in place of its own ([shown]). Lifting on a
 * letter [land]s it for the drawer to open at ([landing]); lifting on ★, the top, leaves home as it is,
 * and on the lock that ends the rail of a phone with a private space goes there. Once landed, the letter
 * stays shown until the drawer covers home, or closes before it does ([handedOver]), so nothing
 * flickers as one hands over to the other.
 */
@Stable
class HomeRailState {
    val scrub = RailScrub()
    val landing = RailLanding()

    /** The rail entry under the finger: 0 is ★, then the letters; -1 while no finger is down. */
    var held by mutableIntStateOf(-1)
        private set

    private var landed by mutableIntStateOf(-1)
    private var letters by mutableIntStateOf(0)

    /** The letter home shows instead of itself, held or just landed; -1 for home itself, as over ★ and the lock. */
    val shown: Int get() = if (held in 1..letters) held else landed

    /**
     * The rail heard [entry] under the finger (-1 once it lifts) on a rail of [letters] letters;
     * a lift on a letter lands it and runs [onLand], one past them, on the lock, runs [onLock].
     */
    fun hold(entry: Int, letters: Int, onLand: () -> Unit, onLock: () -> Unit) {
        this.letters = letters
        if (entry >= 0) {
            held = entry
            return
        }
        val last = held
        held = -1
        if (last in 1..letters) {
            landed = last
            landing.land(last)
            onLand()
        } else if (last > letters) {
            onLock()
        }
    }

    /** The drawer now covers home, or closed before it could: home goes back to showing itself. */
    fun handedOver() {
        landed = -1
    }
}
