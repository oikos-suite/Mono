package com.wander.mono.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wander.mono.R
import com.wander.mono.ui.components.ConnectedAction
import com.wander.mono.ui.components.ConnectedButtons
import kotlinx.coroutines.launch

/**
 * A favourite's messages, unfolded under its row: its latest conversations, the notification's own
 * buttons and, under them, what Mono can do with it: reply (typed on the bar), mark read, snooze. A
 * swipe sideways throws the notification away, when the shade would let it; TalkBack has it as an action.
 */
@Composable
internal fun MessagesCard(messages: AppPreview, previews: NotificationPreviewViewModel, modifier: Modifier = Modifier) {
    val replying by previews.replying.collectAsStateWithLifecycle()
    val answering = replying == messages.key
    val scope = rememberCoroutineScope()
    // A newer notification starts with a fresh swipe state, even when the last one was swiped away.
    // Only the state is keyed: the content stays, and updates in place.
    val swipe = key(messages.preview.key) { rememberSwipeToDismissBoxState() }
    val dismiss = stringResource(R.string.preview_dismiss)
    val title = stringResource(R.string.favorite_messages_pane, messages.app.label)
    SwipeToDismissBox(
        state = swipe,
        backgroundContent = {},
        modifier = modifier.inViewWhile(answering),
        gesturesEnabled = messages.preview.isClearable && !answering,
        onDismiss = { if (!previews.dismiss(messages)) scope.launch { swipe.reset() } },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = HomeCardMargin, bottom = 8.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(HomeCardCorner))
                .padding(8.dp)
                .semantics {
                    paneTitle = title
                    if (messages.preview.isClearable) {
                        customActions = listOf(CustomAccessibilityAction(dismiss) { previews.dismiss(messages) })
                    }
                },
        ) {
            messages.preview.expansion.conversations.forEach { conversation ->
                key(conversation.key) { ConversationRow(conversation) { previews.open(messages, conversation) } }
            }
            MessageButtons(messages, answering, previews)
        }
    }
}

@Composable
private fun MessageButtons(messages: AppPreview, answering: Boolean, previews: NotificationPreviewViewModel) {
    val own = messages.preview.expansion.actions.map { action ->
        ConnectedAction(action.label) { previews.fire(action) }
    }
    val reply = messages.preview.reply?.takeUnless { answering }?.let {
        val label = it.label.ifBlank { stringResource(R.string.preview_reply) }
        ConnectedAction(label, main = true) { previews.setReplying(messages, open = true) }
    }
    val mono = listOfNotNull(
        reply,
        ConnectedAction(stringResource(R.string.preview_mark_read)) { previews.markRead(messages) },
        ConnectedAction(stringResource(R.string.preview_mute_hour)) { previews.mute(messages) },
    )
    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (own.isNotEmpty()) ConnectedButtons(own)
        ConnectedButtons(mono)
    }
}
