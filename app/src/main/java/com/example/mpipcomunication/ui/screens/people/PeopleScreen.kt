package com.example.mpipcomunication.ui.screens.people

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpipcomunication.R
import com.example.mpipcomunication.ui.theme.FinkiConfirmDialog
import com.example.mpipcomunication.ui.theme.FinkiOutlinedButton
import com.example.mpipcomunication.ui.theme.FinkiTopBar
import com.example.mpipcomunication.ui.theme.PersonAvatar
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Еден поврзан негувател или лекар. */
data class PersonItem(
    val id: String,
    val fullName: String,
    val role: String,
)

/** Податоците на екранот „Мои луѓе“. Доаѓаат од [PeopleViewModel]. */
data class PeopleUiState(
    val people: List<PersonItem>,
    /** Лицето за кое е отворено прашањето „Да се отстрани?“, или null. */
    val personToRemove: PersonItem? = null,
)

/**
 * Екран „Мои луѓе“: сите со кои најавениот корисник е веќе поврзан преку кодот.
 * Нема одобрување, бидејќи со давањето на кодот лицето веќе се согласило. Stateless.
 */
@Composable
fun PeopleScreen(
    state: PeopleUiState,
    onCallClick: (PersonItem) -> Unit,
    onRemoveClick: (PersonItem) -> Unit,
    onRemoveConfirm: () -> Unit,
    onRemoveDismiss: () -> Unit,
    onAddClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            FinkiTopBar("Мои луѓе", onBackClick)

            // Листата се лизга; „Додади човек“ секогаш останува видливо.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
            ) {
                if (state.people.isEmpty()) {
                    Text(
                        "Сè уште немате поврзани луѓе. Допрете „Додади човек“ за да се поврзете.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    Text(
                        "Поврзани",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    state.people.forEach { person ->
                        PersonCard(
                            person = person,
                            onCallClick = { onCallClick(person) },
                            onRemoveClick = { onRemoveClick(person) },
                        )
                    }
                }
            }

            FinkiOutlinedButton(
                text = "Додади човек",
                onClick = onAddClick,
                icon = Icons.Rounded.Add,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
            )
        }
    }

    state.personToRemove?.let { person ->
        RemoveDialog(person = person, onConfirm = onRemoveConfirm, onDismiss = onRemoveDismiss)
    }
}

@Composable
private fun PersonCard(person: PersonItem, onCallClick: () -> Unit, onRemoveClick: () -> Unit) {
    val x = FinkiTheme.extra
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FinkiDimens.RadiusMd),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, x.divider),
    ) {
        Row(
            modifier = Modifier.padding(start = FinkiDimens.Space4, top = FinkiDimens.Space4, end = FinkiDimens.Space4),
            horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        ) {
            // При многу голем фонт кругот се крие, за името да има доволно место.
            if (LocalDensity.current.fontScale <= 1.3f) PersonAvatar(person.fullName)
            Column(Modifier.weight(1f)) {
                Column(Modifier.semantics(mergeDescendants = true) {}) {
                    Text(person.fullName, style = MaterialTheme.typography.titleMedium)
                    Text(person.role, style = MaterialTheme.typography.bodyMedium, color = x.inkMuted)
                }
                TextButton(
                    onClick = onRemoveClick,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .heightIn(min = FinkiDimens.TargetMin)
                        .semantics { contentDescription = "Отстрани: ${person.fullName}" },
                ) {
                    // Намерно ненаметливо: сиво и тенко, а подвлечено за да се знае дека се допира.
                    Text(
                        "Отстрани",
                        style = MaterialTheme.typography.bodySmall,
                        color = x.inkMuted,
                        textDecoration = TextDecoration.Underline,
                    )
                }
            }
            Surface(
                onClick = onCallClick,
                modifier = Modifier.size(FinkiDimens.TargetMin),
                shape = RoundedCornerShape(FinkiDimens.RadiusMd),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = x.link,
                border = BorderStroke(2.dp, x.border),
            ) {
                Icon(
                    painterResource(R.drawable.ic_call),
                    contentDescription = "Повикај: ${person.fullName}",
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
    }
}

/** Прашање пред отстранување, за да не се избрише некој со случаен допир. */
@Composable
private fun RemoveDialog(person: PersonItem, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    FinkiConfirmDialog(
        title = "Да се отстрани ${person.fullName}?",
        body = "Ова лице повеќе нема да може да ви пише и да ве повика. За повторно поврзување ќе треба нов код.",
        confirmText = "Отстрани",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

private val previewPeople = listOf(
    PersonItem("1", "Ана Петрова", "Негувател"),
    PersonItem("2", "Д-р Елена Костова", "Лекар"),
    PersonItem("3", "Иван Илиев", "Негувател"),
)

@Preview(name = "Мои луѓе – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Мои луѓе – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Мои луѓе – голем фонт", widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun PeopleScreenPreview() = FinkiTheme {
    PeopleScreen(PeopleUiState(previewPeople), {}, {}, {}, {}, {}, {})
}

@Preview(name = "Мои луѓе – празна листа", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun PeopleScreenEmptyPreview() = FinkiTheme {
    PeopleScreen(PeopleUiState(emptyList()), {}, {}, {}, {}, {}, {})
}
