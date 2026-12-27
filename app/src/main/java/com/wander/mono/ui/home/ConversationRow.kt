package com.wander.mono.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.notifications.PreviewConversation
import com.wander.mono.core.notifications.Redaction
import com.wander.mono.ui.components.PressMorph
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.instantPress

/**
 * One conversation of an app's messages: who it is with and since when, over its last words. A tap opens
 * it in its app. Content the system or the app hides says so instead of guessing.
 */
@Composable
internal fun ConversationRow(conversation: PreviewConversation, onOpen: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val name = conversation.title.takeUnless { conversation.redaction == Redaction.Hidden }
    Row(
        Modifier
            .fillMaxWidth()
            .expressivePress(interaction, PressMorph.squarer(ROW_CORNER))
            .instantPress(interaction)
            .clickable(
                interaction,
                ripple(),
                onClickLabel = stringResource(R.string.preview_open_conversation),
                onClick = onOpen,
            )
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Face(name)
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(
                    R.string.preview_message_head,
                    name ?: stringResource(R.string.preview_content_hidden),
                    glanceTime(conversation.at),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            conversation.messages.forEach { message ->
                // One to one, the name above already says who it is from.
                val sender = message.sender.takeUnless { it == name }
                Text(
                    sender?.let { stringResource(R.string.preview_message_line, it, message.text) } ?: message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Who it is, as the first letter of their [name] on one of the theme's three accents, always the same one. */
@Composable
private fun Face(name: String?) {
    val scheme = MaterialTheme.colorScheme
    val tones = listOf(
        scheme.primaryContainer to scheme.onPrimaryContainer,
        scheme.secondaryContainer to scheme.onSecondaryContainer,
        scheme.tertiaryContainer to scheme.onTertiaryContainer,
    )
    val (container, content) = tones[name.hashCode().mod(tones.size)]
    val initial = name?.firstOrNull { it.isLetterOrDigit() }?.uppercase()
    Box(
        Modifier.size(36.dp).background(container, MaterialShapes.Cookie12Sided.toShape()),
        contentAlignment = Alignment.Center,
    ) {
        if (initial != null) {
            val style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            Text(initial, style = style, color = content)
        } else {
            Icon(painterResource(R.drawable.sym_lock), null, Modifier.size(18.dp), content)
        }
    }
}

private val ROW_CORNER = 18.dp
