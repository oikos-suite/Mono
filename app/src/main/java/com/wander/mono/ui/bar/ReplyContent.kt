package com.wander.mono.ui.bar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.notifications.Redaction
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.home.NotificationRow

/**
 * The bar as a reply to [row]: its app's icon, the text, and Send. It takes the keyboard as it opens.
 * [onSend] returns true once sent, which clears the text; a reply that could not go stays typed.
 */
@Composable
internal fun ReplyContent(row: NotificationRow, icons: AppIcons, onSend: (String) -> Boolean) {
    var text by rememberSaveable(row.key) { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(row.key) {
        withFrameNanos { }
        focus.requestFocus()
    }
    val send = {
        if (text.isNotBlank() && onSend(text.trim())) text = ""
    }
    val to = row.preview.expansion.conversations.firstOrNull()?.takeIf { it.redaction != Redaction.Hidden }?.title
    Row(
        Modifier.fillMaxSize().padding(start = 14.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(row.app.key, icons, size = 36.dp)
        BarInput(
            value = text,
            onValueChange = { text = it },
            hint = to?.let { stringResource(R.string.bar_reply_to, it) }
                ?: row.preview.reply?.hint
                ?: stringResource(R.string.preview_reply_hint),
            modifier = Modifier.weight(1f).focusRequester(focus),
            maxLines = MAX_LINES,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Send,
            ),
            keyboardActions = KeyboardActions(onSend = { send() }),
        )
        FilledIconButton(onClick = send, enabled = text.isNotBlank()) {
            Icon(painterResource(R.drawable.sym_send), stringResource(R.string.preview_send))
        }
    }
}

/** What the bar holds at rest; a longer reply scrolls inside it. */
private const val MAX_LINES = 2
