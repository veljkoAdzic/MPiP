package com.example.mpipcomunication.ui.screens.settings

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpipcomunication.R
import com.example.mpipcomunication.ui.theme.FinkiConfirmDialog
import com.example.mpipcomunication.ui.theme.FinkiFooter
import com.example.mpipcomunication.ui.theme.FinkiOutlinedButton
import com.example.mpipcomunication.ui.theme.FinkiTopBar
import com.example.mpipcomunication.ui.theme.PersonAvatar
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Податоците на екранот „Поставки“. Доаѓаат од [SettingsViewModel]. */
data class SettingsUiState(
    val fullName: String,
    val phone: String,
    val peopleCount: Int,
    val permissions: PermissionStatus,
    /** true додека е отворено прашањето „Дали сте сигурни?“. */
    val isLogoutAsked: Boolean = false,
)

/** Екран „Поставки“ за сите улоги: податоци, три реда и одјава. Stateless. */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onPeopleClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onMicrophoneClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onLogoutConfirm: () -> Unit,
    onLogoutDismiss: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        ) {
            FinkiTopBar("Поставки", onBackClick)
            BoxWithConstraints(Modifier.weight(1f)) {
                // „Одјави се“ и подножјето се при дното, а ако нема место сè се лизга заедно.
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4)) {
                        Profile(state.fullName, state.phone)
                        SettingsRow(R.drawable.ic_people, "Мои луѓе", state.peopleCount.toString(), onPeopleClick)
                        SettingsRow(
                            icon = R.drawable.ic_bell,
                            label = "Известувања",
                            value = if (state.permissions.notificationsEnabled) "Вклучени" else "Исклучени",
                            onClick = onNotificationsClick,
                        )
                        SettingsRow(
                            icon = R.drawable.ic_mic,
                            label = "Микрофон",
                            value = if (state.permissions.microphoneAllowed) "Дозволен" else "Не е дозволен",
                            onClick = onMicrophoneClick,
                        )
                    }
                    Column {
                        FinkiOutlinedButton(
                            text = "Одјави се",
                            onClick = onLogoutClick,
                            icon = ImageVector.vectorResource(R.drawable.ic_logout),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = FinkiDimens.Space5)
                                .padding(bottom = FinkiDimens.Space5),
                        )
                        // Бојата на подножјето продолжува и под системската лента.
                        Box(Modifier.background(FinkiTheme.extra.surfaceSunken).navigationBarsPadding()) {
                            FinkiFooter()
                        }
                    }
                }
            }
        }
    }

    if (state.isLogoutAsked) {
        FinkiConfirmDialog(
            title = "Дали сте сигурни?",
            body = "Ако се одјавите, за повторно да влезете ќе ви требаат вашата е-пошта и лозинка.",
            confirmText = "Одјави се",
            onConfirm = onLogoutConfirm,
            onDismiss = onLogoutDismiss,
        )
    }
}

@Composable
private fun Profile(fullName: String, phone: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = FinkiDimens.Space5),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
    ) {
        PersonAvatar(fullName, size = 72.dp)
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
            Text(fullName, style = MaterialTheme.typography.titleLarge)
            Text(phone, style = MaterialTheme.typography.bodyMedium, color = FinkiTheme.extra.inkMuted)
        }
    }
}

/** Ред со икона, име и моменталната вредност. Целиот ред се допира. */
@Composable
private fun SettingsRow(@DrawableRes icon: Int, label: String, value: String, onClick: () -> Unit) {
    val x = FinkiTheme.extra
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 68.dp)
                .padding(vertical = FinkiDimens.Space2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = x.link,
                modifier = Modifier.size(FinkiDimens.IconMd),
            )
            // При голем фонт вредноста минува во нов ред под името.
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(value, style = MaterialTheme.typography.bodyMedium, color = x.inkMuted)
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = x.inkMuted,
                modifier = Modifier.size(FinkiDimens.IconMd),
            )
        }
        HorizontalDivider(color = x.divider)
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

@Preview(name = "Поставки – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Поставки – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Поставки – голем фонт", widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun SettingsScreenPreview() = FinkiTheme {
    SettingsScreen(
        state = SettingsUiState(
            fullName = "Марија Илиева",
            phone = "070 000 000",
            peopleCount = 3,
            permissions = PermissionStatus(notificationsEnabled = true, microphoneAllowed = true),
        ),
        onPeopleClick = {},
        onNotificationsClick = {},
        onMicrophoneClick = {},
        onLogoutClick = {},
        onLogoutConfirm = {},
        onLogoutDismiss = {},
        onBackClick = {},
    )
}
