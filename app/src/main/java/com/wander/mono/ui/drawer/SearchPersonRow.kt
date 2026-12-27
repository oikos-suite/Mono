package com.wander.mono.ui.drawer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.contacts.ContactReach
import com.wander.mono.core.contacts.reachOf
import com.wander.mono.ui.components.AppIcons

/**
 * A contact: tapping opens it in the contacts app. It ends in its quickest ways to reach it, calling and
 * texting or else mailing, each only when the contact has a number or an address for it, and only when
 * [onReach] is given.
 */
@Composable
fun PersonRow(
    hit: SearchHit.Person,
    icons: AppIcons,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    onReach: ((ContactReach) -> Unit)? = null,
) {
    SymbolRow(
        symbol = R.drawable.sym_person,
        title = hit.label,
        subtitle = stringResource(R.string.search_contact),
        clickLabel = R.string.action_open,
        icons = icons,
        onClick = onOpen,
        modifier = modifier,
        matched = hit.matched,
    ) {
        if (onReach != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                reachOf(hit.contact).take(MAX_WAYS).forEach { how -> ReachButton(how, hit.label) { onReach(how) } }
            }
        }
    }
}

/** One way to reach the contact, read out with whom it reaches ("Call Léa"). */
@Composable
private fun ReachButton(how: ContactReach, name: String, onClick: () -> Unit) {
    val (label, symbol) = when (how) {
        ContactReach.Call -> R.string.search_reach_call to R.drawable.sym_call
        ContactReach.Message -> R.string.search_reach_message to R.drawable.sym_chat
        ContactReach.Email -> R.string.search_reach_email to R.drawable.sym_mail
    }
    val scheme = MaterialTheme.colorScheme
    val colors = if (LocalTopHit.current) {
        IconButtonDefaults.filledTonalIconButtonColors(scheme.surfaceContainerHighest, scheme.onSurface)
    } else {
        IconButtonDefaults.filledTonalIconButtonColors()
    }
    FilledTonalIconButton(onClick, shapes = IconButtonDefaults.shapes(), colors = colors) {
        Icon(painterResource(symbol), stringResource(R.string.search_reach_spoken, stringResource(label), name))
    }
}

/** Calling and texting, or mailing: more would leave the name no room. */
private const val MAX_WAYS = 2
