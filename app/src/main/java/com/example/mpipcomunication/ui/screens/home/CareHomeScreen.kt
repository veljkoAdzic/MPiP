package com.example.mpipcomunication.ui.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpipcomunication.R
import com.example.mpipcomunication.ui.screens.messages.ConversationItem
import com.example.mpipcomunication.ui.screens.messages.ConversationList
import com.example.mpipcomunication.ui.theme.FinkiPrimaryButton
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Податоците на почетниот екран на негувателот и лекарот. Доаѓаат од [CareHomeViewModel]. */
data class CareHomeUiState(
    val fullName: String,
    val role: String,
    val conversations: List<ConversationItem>,
)

/**
 * Почетен екран „Пораки“ за негувател и за лекар. Ист екран за двете улоги:
 * се разликуваат името, улогата и луѓето во листата. Stateless.
 */
@Composable
fun CareHomeScreen(
    state: CareHomeUiState,
    onConversationClick: (ConversationItem) -> Unit,
    onAddByCodeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            CareHomeHeader(state.fullName, state.role, onSettingsClick)

            // Листата се лизга; „Додади со код“ секогаш останува видливо.
            if (state.conversations.isEmpty()) {
                Text(
                    "Сè уште немате поврзани луѓе. Допрете „Додади со код“ и внесете го кодот од лицето.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
                )
            } else {
                ConversationList(state.conversations, onConversationClick, Modifier.weight(1f))
            }

            FinkiPrimaryButton(
                text = "Додади со код",
                onClick = onAddByCodeClick,
                icon = Icons.Rounded.Add,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
            )
        }
    }
}

/** Наслов, кој е најавен, и копче за „Поставки“. Нема „Назад“, бидејќи ова е почетниот екран. */
@Composable
private fun CareHomeHeader(fullName: String, role: String, onSettingsClick: () -> Unit) {
    val x = FinkiTheme.extra
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FinkiDimens.Space5)
            .padding(top = FinkiDimens.Space4, bottom = FinkiDimens.Space2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Пораки",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text("$fullName · $role", style = MaterialTheme.typography.bodyMedium, color = x.inkMuted)
        }
        Surface(
            onClick = onSettingsClick,
            modifier = Modifier.size(FinkiDimens.TargetMin),
            shape = RoundedCornerShape(FinkiDimens.RadiusMd),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = x.link,
            border = BorderStroke(2.dp, x.border),
        ) {
            Icon(
                painterResource(R.drawable.ic_settings),
                contentDescription = "Поставки",
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

private val previewCaregiver = CareHomeUiState(
    fullName = "Ана Петрова",
    role = "Негувател",
    conversations = listOf(
        ConversationItem("1", "Марија Илиева", "Постаро лице", "09:24", "Ќе дојдеш ли денес?", unreadCount = 1),
        ConversationItem("2", "Петар Стојанов", "Постаро лице", "08:40", "Вие: Се гледаме утре"),
        ConversationItem("3", "Д-р Елена Костова", "Лекар", "вчера", "Се гледаме на контрола"),
    ),
)

private val previewDoctor = CareHomeUiState(
    fullName = "Д-р Елена Костова",
    role = "Лекар",
    conversations = listOf(
        ConversationItem("1", "Стојан Ристов", "Постаро лице", "09:05", "Притисокот ми е 140 со 85.", unreadCount = 1),
        ConversationItem("2", "Марија Илиева", "Постаро лице", "вчера", "Вие: Се гледаме на контрола"),
    ),
)

@Preview(name = "Негувател – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Негувател – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Негувател – голем фонт", widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun CaregiverHomePreview() = FinkiTheme { CareHomeScreen(previewCaregiver, {}, {}, {}) }

@Preview(name = "Лекар – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Лекар – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DoctorHomePreview() = FinkiTheme { CareHomeScreen(previewDoctor, {}, {}, {}) }

@Preview(name = "Негувател – празна листа", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun CareHomeEmptyPreview() = FinkiTheme {
    CareHomeScreen(previewCaregiver.copy(conversations = emptyList()), {}, {}, {})
}
