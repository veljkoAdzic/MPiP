package com.example.mpipcomunication.ui.screens.chat

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpipcomunication.R
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Една порака во разговорот. */
data class ChatMessageItem(
    val id: String,
    val text: String,
    val fromMe: Boolean,
    val time: String,
    /** false додека пораката чека интернет. */
    val isSent: Boolean = true,
    /** „Денес“, „Вчера“ или датум, само на првата порака од денот. */
    val dayLabel: String? = null,
)

/** Податоците на екранот за разговор. Доаѓаат од [ChatViewModel]. */
data class ChatUiState(
    val fullName: String,
    val role: String,
    val callLabel: String,
    val isOnline: Boolean,
    val messages: List<ChatMessageItem>,
    /** Копчиња што веднаш испраќаат порака. Празно за негувател и лекар. */
    val quickReplies: List<String> = emptyList(),
)

/** Разговор со едно лице. Ист екран со и без интернет: разликата ја прави [ChatUiState.isOnline]. Stateless. */
@Composable
fun ChatScreen(
    state: ChatUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onQuickReplyClick: (String) -> Unit,
    onCallClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            ChatTopBar(state, onCallClick, onBackClick)
            if (!state.isOnline) NoInternetBanner()
            MessageList(state, Modifier.weight(1f))
            MessageComposer(state.quickReplies, draft, onDraftChange, onSendClick, onQuickReplyClick)
        }
    }
}

@Composable
private fun ChatTopBar(state: ChatUiState, onCallClick: () -> Unit, onBackClick: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = FinkiDimens.Space2, end = FinkiDimens.Space4)
                    .padding(vertical = FinkiDimens.Space3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClick, modifier = Modifier.size(FinkiDimens.TargetMin)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = FinkiTheme.extra.link,
                        modifier = Modifier.size(FinkiDimens.IconMd),
                    )
                }
                Column(Modifier.weight(1f).padding(horizontal = FinkiDimens.Space2)) {
                    Text(
                        state.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(state.role, style = MaterialTheme.typography.bodySmall, color = FinkiTheme.extra.inkMuted)
                }
                PrimaryIconButton(R.drawable.ic_call, state.callLabel, onCallClick)
            }
            HorizontalDivider(color = FinkiTheme.extra.divider)
        }
    }
}

/** Лента што се гледа само додека нема интернет. Читачот на екран ја кажува сам штом ќе се појави. */
@Composable
private fun NoInternetBanner() {
    val x = FinkiTheme.extra
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(x.statusReviewBg)
            .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space3)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
    ) {
        Icon(
            painterResource(R.drawable.ic_no_internet),
            contentDescription = null,
            tint = x.statusReview,
            modifier = Modifier.size(24.dp),
        )
        Text(
            "Нема интернет. Пораките ќе се испратат сами кога ќе се врати.",
            style = MaterialTheme.typography.labelSmall,
            color = x.statusReview,
        )
    }
}

@Composable
private fun MessageList(state: ChatUiState, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    // Листата е свртена, па 0 е најновата порака. По испраќање секогаш се гледа таа.
    LaunchedEffect(state.messages.lastOrNull()?.id) { listState.scrollToItem(0) }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        reverseLayout = true,
        contentPadding = PaddingValues(FinkiDimens.Space4),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3, Alignment.Bottom),
    ) {
        items(state.messages.asReversed(), key = { it.id }) { message ->
            Column(Modifier.fillMaxWidth()) {
                if (message.dayLabel != null) {
                    Text(
                        message.dayLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = FinkiTheme.extra.inkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = FinkiDimens.Space3),
                    )
                }
                MessageBubble(message, senderName = state.fullName)
            }
        }
    }
}

/** Моите пораки се десно и обоени, добиените се лево со рамка. */
@Composable
private fun MessageBubble(message: ChatMessageItem, senderName: String) {
    val x = FinkiTheme.extra
    val colors = MaterialTheme.colorScheme
    val waiting = message.fromMe && !message.isSent
    val status = when {
        waiting -> "Се чека интернет"
        message.fromMe -> "Испратена · ${message.time}"
        else -> message.time
    }
    val sender = if (message.fromMe) "Вие" else senderName
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "$sender: ${message.text}. $status" },
        contentAlignment = if (message.fromMe) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.82f),
            horizontalAlignment = if (message.fromMe) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space1),
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = FinkiDimens.RadiusLg,
                    topEnd = FinkiDimens.RadiusLg,
                    bottomStart = if (message.fromMe) FinkiDimens.RadiusLg else 4.dp,
                    bottomEnd = if (message.fromMe) 4.dp else FinkiDimens.RadiusLg,
                ),
                color = if (message.fromMe) colors.primary else colors.surfaceContainerLow,
                contentColor = if (message.fromMe) colors.onPrimary else colors.onSurface,
                border = if (message.fromMe) null else BorderStroke(1.dp, x.border),
            ) {
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = FinkiDimens.Space4, vertical = FinkiDimens.Space3),
                )
            }
            val statusColor = if (waiting) x.statusReview else x.inkMuted
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
            ) {
                // Состојбата има икона и текст, не само боја.
                val iconModifier = Modifier.size(18.dp)
                if (waiting) {
                    Icon(painterResource(R.drawable.ic_clock), null, iconModifier, tint = statusColor)
                } else if (message.fromMe) {
                    Icon(Icons.Rounded.Check, null, iconModifier, tint = statusColor)
                }
                Text(status, style = MaterialTheme.typography.bodySmall, color = statusColor)
            }
        }
    }
}

/** Брзи одговори, поле за пишување и копче „Испрати“. Се крева заедно со тастатурата. */
@Composable
private fun MessageComposer(
    quickReplies: List<String>,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onQuickReplyClick: (String) -> Unit,
) {
    val x = FinkiTheme.extra
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surfaceContainerLow) {
        Column(Modifier.navigationBarsPadding().imePadding()) {
            HorizontalDivider(color = x.divider)
            Column(
                modifier = Modifier.padding(horizontal = FinkiDimens.Space4, vertical = FinkiDimens.Space3),
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
            ) {
                if (quickReplies.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3)) {
                    quickReplies.forEach { reply ->
                        OutlinedButton(
                            onClick = { onQuickReplyClick(reply) },
                            modifier = Modifier.weight(1f).heightIn(min = FinkiDimens.TargetMin),
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.background,
                                contentColor = x.link,
                            ),
                            border = BorderStroke(2.dp, x.border),
                            contentPadding = PaddingValues(FinkiDimens.Space3),
                        ) {
                            Text(reply, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        modifier = Modifier.weight(1f).heightIn(min = 60.dp),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        placeholder = { Text("Напишете порака", style = MaterialTheme.typography.bodyLarge) },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        maxLines = 4,
                        shape = RoundedCornerShape(FinkiDimens.RadiusMd),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.background,
                            unfocusedContainerColor = colors.background,
                            focusedBorderColor = x.focus,
                            unfocusedBorderColor = x.border,
                            focusedPlaceholderColor = x.inkMuted,
                            unfocusedPlaceholderColor = x.inkMuted,
                        ),
                    )
                    PrimaryIconButton(R.drawable.ic_send, "Испрати", onSendClick, Modifier.size(60.dp))
                }
            }
        }
    }
}

@Composable
private fun PrimaryIconButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.size(FinkiDimens.TargetMin),
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(FinkiDimens.RadiusMd),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Icon(painterResource(icon), contentDescription = description, modifier = Modifier.size(FinkiDimens.IconMd))
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

private val previewOnline = ChatUiState(
    fullName = "Ана Петрова",
    role = "Негувател",
    callLabel = "Повикај ја Ана",
    isOnline = true,
    messages = listOf(
        ChatMessageItem("1", "Добро утро! Како спиевте?", fromMe = false, time = "09:12", dayLabel = "Денес"),
        ChatMessageItem("2", "Добро утро, Ана. Спиев убаво.", fromMe = true, time = "09:14"),
        ChatMessageItem("3", "Одлично. Доаѓам во 11 часот.", fromMe = false, time = "09:20"),
    ),
    quickReplies = ElderQuickReplies,
)

private val previewOffline = previewOnline.copy(
    isOnline = false,
    messages = previewOnline.messages.take(2) +
        ChatMessageItem("4", "Ќе дојдеш ли денес?", fromMe = true, time = "09:24", isSent = false),
)

@Composable
private fun ChatPreview(state: ChatUiState) = FinkiTheme {
    ChatScreen(state, draft = "", {}, {}, {}, {}, {})
}

@Preview(name = "Разговор – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Разговор – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Разговор – голем фонт", widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun ChatOnlinePreview() = ChatPreview(previewOnline)

@Preview(name = "Без интернет – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Без интернет – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChatOfflinePreview() = ChatPreview(previewOffline)
