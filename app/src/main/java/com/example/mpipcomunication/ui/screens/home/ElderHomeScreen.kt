package com.example.mpipcomunication.ui.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpipcomunication.R
import com.example.mpipcomunication.ui.theme.ActionTile
import com.example.mpipcomunication.ui.theme.FinkiPrimaryButton
import com.example.mpipcomunication.ui.theme.PersonAvatar
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Негувателот што постарото лице може да го повика директно од почетниот екран. */
data class HomeCaregiver(
    val fullName: String,
    val role: String,
    /** Целиот текст на копчето, бидејќи „ја/го“ зависи од лицето. */
    val callLabel: String,
)

/** Податоците на почетниот екран. Доаѓаат од [ElderHomeViewModel]. */
data class ElderHomeUiState(
    val greeting: String,
    val date: String,
    /** null кога нема поврзан негувател; тогаш картичката не се прикажува. */
    val caregiver: HomeCaregiver?,
    val unreadMessages: Int = 0,
)

/** Поздрав според часот, на пр. „Добро утро, Марија“. */
fun greetingFor(firstName: String, now: Date): String {
    val hour = Calendar.getInstance().apply { time = now }.get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 4..11 -> "Добро утро"
        in 12..17 -> "Добар ден"
        else -> "Добра вечер"
    }
    return if (firstName.isBlank()) greeting else "$greeting, $firstName"
}

/** Датум на македонски, на пр. „Четврток, 17 декември“. */
fun homeDate(now: Date): String {
    val mk = Locale.forLanguageTag("mk")
    return SimpleDateFormat("EEEE, d MMMM", mk).format(now).replaceFirstChar { it.uppercase(mk) }
}

/** „1 нова“, „2 нови“, „21 нова“; null кога нема непрочитани пораки. */
private fun unreadLabel(count: Int): String? = when {
    count <= 0 -> null
    count % 10 == 1 && count % 100 != 11 -> "$count нова"
    else -> "$count нови"
}

/** Почетен екран за постарото лице: повик до негувателот и четири големи плочки. Stateless. */
@Composable
fun ElderHomeScreen(
    state: ElderHomeUiState,
    onCallCaregiverClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onCallDoctorClick: () -> Unit,
    onPeopleClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
            // Кога фонтот е голем за екранот, плочките одат една под друга за да не се кршат зборовите.
            val twoColumns = maxWidth >= 340.dp * LocalDensity.current.fontScale
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    // Плочките го пополнуваат екранот, а ако нема место содржината се лизга.
                    .heightIn(min = maxHeight)
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
            ) {
                Header(state)
                state.caregiver?.let { CaregiverCard(it, onCallCaregiverClick) }

                val messages: @Composable (Modifier) -> Unit = {
                    ActionTile("Пораки", icon(R.drawable.ic_message), onMessagesClick, it, badge = unreadLabel(state.unreadMessages))
                }
                val doctor: @Composable (Modifier) -> Unit = {
                    ActionTile("Повикај лекар", icon(R.drawable.ic_medical), onCallDoctorClick, it)
                }
                val people: @Composable (Modifier) -> Unit = {
                    ActionTile("Мои луѓе", icon(R.drawable.ic_people), onPeopleClick, it)
                }
                val settings: @Composable (Modifier) -> Unit = {
                    ActionTile("Поставки", icon(R.drawable.ic_settings), onSettingsClick, it)
                }
                if (twoColumns) {
                    listOf(messages to doctor, people to settings).forEach { (left, right) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
                        ) {
                            left(Modifier.weight(1f).fillMaxHeight())
                            right(Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                } else {
                    listOf(messages, doctor, people, settings).forEach { it(Modifier.fillMaxWidth()) }
                }
            }
        }
    }
}

@Composable
private fun icon(id: Int): ImageVector = ImageVector.vectorResource(id)

@Composable
private fun Header(state: ElderHomeUiState) {
    Column(Modifier.fillMaxWidth().padding(bottom = FinkiDimens.Space2)) {
        Text(
            state.greeting,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            state.date,
            style = MaterialTheme.typography.bodyLarge,
            color = FinkiTheme.extra.inkMuted,
        )
    }
}

/** Картичка со негувателот и главната акција на екранот. */
@Composable
private fun CaregiverCard(caregiver: HomeCaregiver, onCallClick: () -> Unit) {
    val x = FinkiTheme.extra
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FinkiDimens.RadiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(2.dp, x.border),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
            ) {
                PersonAvatar(caregiver.fullName, size = 72.dp)
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                    Text(caregiver.fullName, style = MaterialTheme.typography.titleLarge)
                    Text(caregiver.role, style = MaterialTheme.typography.bodyMedium, color = x.inkMuted)
                }
            }
            FinkiPrimaryButton(
                text = caregiver.callLabel,
                onClick = onCallClick,
                icon = icon(R.drawable.ic_call),
                modifier = Modifier.fillMaxWidth().heightIn(min = FinkiDimens.TargetLarge),
            )
        }
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

@Preview(name = "Почетен, постаро лице – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Почетен, постаро лице – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Почетен, постаро лице – голем фонт", widthDp = 360, heightDp = 1200, fontScale = 1.5f)
@Composable
private fun ElderHomeScreenPreview() = FinkiTheme {
    ElderHomeScreen(
        state = ElderHomeUiState(
            greeting = "Добро утро, Марија",
            date = "Четврток, 17 декември",
            caregiver = HomeCaregiver("Ана Петрова", "Негувател", "Повикај ја Ана"),
            unreadMessages = 2,
        ),
        onCallCaregiverClick = {},
        onMessagesClick = {},
        onCallDoctorClick = {},
        onPeopleClick = {},
        onSettingsClick = {},
    )
}
