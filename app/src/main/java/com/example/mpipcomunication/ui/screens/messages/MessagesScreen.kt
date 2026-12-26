package com.example.mpipcomunication.ui.screens.messages

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpipcomunication.ui.theme.FinkiOutlinedButton
import com.example.mpipcomunication.ui.theme.FinkiTopBar
import com.example.mpipcomunication.ui.theme.PersonAvatar
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Едно поврзано лице во листата, со последната порака ако има. */
data class ConversationItem(
    val personId: String,
    val fullName: String,
    val role: String,
    /** null кога со лицето сè уште нема пораки. */
    val time: String?,
    val lastMessage: String?,
    val unreadCount: Int = 0,
)

/** Податоците на екранот „Пораки“. Доаѓаат од [MessagesViewModel]. */
data class MessagesUiState(val conversations: List<ConversationItem>)

/** Време на последната порака: „09:20“ за денес, „вчера“, или датум како „12 дек.“. */
fun conversationTime(sentAt: Date, now: Date): String {
    val mk = Locale.forLanguageTag("mk")
    val yesterday = Calendar.getInstance().apply { time = now; add(Calendar.DAY_OF_YEAR, -1) }.time
    return when {
        isSameDay(sentAt, now) -> SimpleDateFormat("HH:mm", mk).format(sentAt)
        isSameDay(sentAt, yesterday) -> "вчера"
        else -> SimpleDateFormat("d MMM", mk).format(sentAt)
    }
}

internal fun isSameDay(a: Date, b: Date): Boolean {
    val first = Calendar.getInstance().apply { time = a }
    val second = Calendar.getInstance().apply { time = b }
    return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
        first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
}

/**
 * Екран „Пораки“: сите поврзани луѓе, најновиот разговор е прв. Допир на човек го отвора разговорот,
 * и кога сè уште нема пораки, па не треба посебен екран за нова порака. Stateless.
 */
@Composable
fun MessagesScreen(
    state: MessagesUiState,
    onConversationClick: (ConversationItem) -> Unit,
    onAddPersonClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            FinkiTopBar("Пораки", onBackClick)

            // Листата се лизга; „Додади човек“ секогаш останува видливо.
            if (state.conversations.isEmpty()) {
                Text(
                    "Сè уште немате поврзани луѓе. Допрете „Додади човек“ за да го добиете вашиот код.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
                )
            } else {
                ConversationList(state.conversations, onConversationClick, Modifier.weight(1f))
            }

            FinkiOutlinedButton(
                text = "Додади човек",
                onClick = onAddPersonClick,
                icon = Icons.Rounded.Add,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
            )
        }
    }
}

/** Листа на разговори. Иста е за постарото лице, негувателот и лекарот. */
@Composable
internal fun ConversationList(
    conversations: List<ConversationItem>,
    onConversationClick: (ConversationItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier) {
        itemsIndexed(conversations, key = { _, item -> item.personId }) { index, item ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = FinkiDimens.Space5),
                    color = FinkiTheme.extra.divider,
                )
            }
            ConversationRow(item, onClick = { onConversationClick(item) })
        }
    }
}

/** Целиот ред се допира, за да биде лесно да се погоди. */
@Composable
private fun ConversationRow(item: ConversationItem, onClick: () -> Unit) {
    val unread = item.unreadCount > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Отвори разговор", onClick = onClick)
            .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
    ) {
        // При многу голем фонт кругот се крие, за текстот да има доволно место.
        if (LocalDensity.current.fontScale <= 1.3f) PersonAvatar(item.fullName)
        Column(Modifier.weight(1f)) {
            Text(item.fullName, style = MaterialTheme.typography.titleMedium)
            Text(
                if (item.time != null) "${item.role} · ${item.time}" else item.role,
                style = MaterialTheme.typography.bodySmall,
                color = FinkiTheme.extra.inkMuted,
            )
            Text(
                item.lastMessage ?: "Допрете за да напишете порака",
                // Непрочитаната порака е задебелена, за да не се разликува само по бројот.
                style = if (unread) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                color = if (item.lastMessage != null) MaterialTheme.colorScheme.onBackground else FinkiTheme.extra.inkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = FinkiDimens.Space1),
            )
        }
        if (unread) UnreadBadge(item.unreadCount, Modifier.align(Alignment.CenterVertically))
    }
}

/** Круг со бројот на непрочитани пораки. */
@Composable
private fun UnreadBadge(count: Int, modifier: Modifier = Modifier) {
    val description =
        if (count % 10 == 1 && count % 100 != 11) "$count непрочитана порака" else "$count непрочитани пораки"
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(percent = 50))
            .defaultMinSize(minWidth = 34.dp, minHeight = 34.dp)
            .padding(horizontal = FinkiDimens.Space2, vertical = FinkiDimens.Space1)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
        )
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

private val previewConversations = listOf(
    ConversationItem("1", "Ана Петрова", "Негувател", "09:20", "Доаѓам во 11 часот.", unreadCount = 2),
    ConversationItem("2", "Д-р Елена Костова", "Лекар", "вчера", "Вие: Ви благодарам"),
    ConversationItem("3", "Иван Илиев", "Негувател", "12 дек.", "Се слушаме во недела"),
    ConversationItem("4", "Марија Николова", "Негувател", time = null, lastMessage = null),
)

@Preview(name = "Пораки – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Пораки – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Пораки – голем фонт", widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun MessagesScreenPreview() = FinkiTheme {
    MessagesScreen(MessagesUiState(previewConversations), {}, {}, {})
}

@Preview(name = "Пораки – празна листа", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun MessagesScreenEmptyPreview() = FinkiTheme {
    MessagesScreen(MessagesUiState(emptyList()), {}, {}, {})
}
