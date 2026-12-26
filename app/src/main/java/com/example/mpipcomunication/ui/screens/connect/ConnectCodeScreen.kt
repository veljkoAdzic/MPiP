package com.example.mpipcomunication.ui.screens.connect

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpipcomunication.R
import com.example.mpipcomunication.ui.theme.FinkiOutlinedButton
import com.example.mpipcomunication.ui.theme.FinkiPrimaryButton
import com.example.mpipcomunication.ui.theme.FinkiTopBar
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Податоците што ги прикажува екранот за поврзување. Доаѓаат од [ConnectCodeViewModel]. */
data class ConnectCodeUiState(
    val code: String,
    val minutesLeft: Int,
) {
    /** Кодот поделен за полесно читање, на пр. „482 719“. */
    val formattedCode: String get() = code.chunked(3).joinToString(" ")
}

/**
 * Екран „Поврзете се“: постарото лице му го кажува или му го споделува кодот
 * на својот негувател или лекар. Stateless.
 */
@Composable
fun ConnectCodeScreen(
    state: ConnectCodeUiState,
    onShareClick: () -> Unit,
    onDoneClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            FinkiTopBar("Поврзете се", onBackClick)

            // Содржината се лизга ако фонтот е голем; „Готово“ секогаш останува видливо.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space5),
            ) {
                Text(
                    "Кажете му го овој код на вашиот негувател или лекар.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                CodeCard(state)
                FinkiOutlinedButton(
                    text = "Сподели го кодот",
                    onClick = onShareClick,
                    icon = ImageVector.vectorResource(R.drawable.ic_share),
                    modifier = Modifier.fillMaxWidth(),
                )
                ConnectionNote("Само човекот на кого ќе му го дадете кодот ќе може да ви пише и да ве повика.")
            }

            FinkiPrimaryButton(
                text = "Готово",
                onClick = onDoneClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
            )
        }
    }
}

/** Картичка со кодот и колку време уште важи. */
@Composable
private fun CodeCard(state: ConnectCodeUiState) {
    val x = FinkiTheme.extra
    val codeStyle = MaterialTheme.typography.displayLarge.copy(
        fontSize = 60.sp,
        lineHeight = 68.sp,
        letterSpacing = 4.sp,
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FinkiDimens.RadiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(2.dp, x.border),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = FinkiDimens.Space4, vertical = FinkiDimens.Space6),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        ) {
            Text(
                state.formattedCode,
                style = codeStyle,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                // Се намалува за кодот секогаш да е цел во еден ред (тесен екран, голем фонт).
                autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = 60.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    // Читачот на екран ги чита цифрите една по една.
                    .semantics { contentDescription = "Код: " + state.code.toList().joinToString(" ") },
            )
            Text(
                "Важи уште ${state.minutesLeft} ${if (state.minutesLeft == 1) "минута" else "минути"}",
                style = MaterialTheme.typography.bodyMedium,
                color = x.inkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Обоено поле со икона и кратко објаснување за поврзувањето. */
@Composable
internal fun ConnectionNote(text: String) {
    val x = FinkiTheme.extra
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FinkiDimens.RadiusMd),
        color = x.statusOkBg,
        contentColor = x.statusOk,
    ) {
        Row(
            modifier = Modifier.padding(FinkiDimens.Space4),
            horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
        ) {
            Icon(
                painterResource(R.drawable.ic_people),
                contentDescription = null,
                modifier = Modifier.size(FinkiDimens.IconMd),
            )
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

@Preview(name = "Поврзување – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Поврзување – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Поврзување – голем фонт", widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun ConnectCodeScreenPreview() = FinkiTheme {
    ConnectCodeScreen(
        state = ConnectCodeUiState(code = "482719", minutesLeft = 10),
        onShareClick = {},
        onDoneClick = {},
        onBackClick = {},
    )
}
