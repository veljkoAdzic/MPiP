package com.example.mpipcomunication.ui.screens.connect

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpipcomunication.ui.screens.auth.UserRole
import com.example.mpipcomunication.ui.theme.FinkiPrimaryButton
import com.example.mpipcomunication.ui.theme.FinkiTopBar
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

internal const val CODE_LENGTH = 6

/**
 * Екран „Внесете код“: негувателот или лекарот го внесува кодот што му го кажало лицето.
 * Со точен код поврзувањето е веднаш, без одобрување. Stateless.
 */
@Composable
fun EnterCodeScreen(
    role: UserRole,
    code: String,
    errorMessage: String?,
    onCodeChange: (String) -> Unit,
    onConnectClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
            FinkiTopBar("Внесете код", onBackClick)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space4),
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space5),
            ) {
                Text(
                    if (role == UserRole.Doctor) {
                        "Побарајте го 6-цифрениот код од вашиот пациент."
                    } else {
                        "Побарајте го 6-цифрениот код од лицето за кое се грижите."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                CodeField(code, errorMessage, onCodeChange, onConnectClick)
                FinkiPrimaryButton(
                    text = "Поврзи се",
                    onClick = onConnectClick,
                    modifier = Modifier.fillMaxWidth(),
                )
                ConnectionNote("Штом ќе се поврзете, ќе можете да пишувате и да повикувате.")
            }
        }
    }
}

/** Големо поле за 6 цифри, прикажани како „482 719“, со порака за грешка под него. */
@Composable
private fun CodeField(
    code: String,
    errorMessage: String?,
    onCodeChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    val x = FinkiTheme.extra
    // Големината е во dp за целиот код да собере во еден ред и при голем фонт.
    val density = LocalDensity.current
    val codeStyle = with(density) {
        MaterialTheme.typography.displayLarge.copy(
            fontSize = 48.dp.toSp(),
            lineHeight = 56.dp.toSp(),
            letterSpacing = 2.dp.toSp(),
            textAlign = TextAlign.Center,
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)) {
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Код од 6 цифри" },
            textStyle = codeStyle,
            placeholder = {
                Text(
                    "000 000",
                    style = codeStyle,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                )
            },
            singleLine = true,
            isError = errorMessage != null,
            visualTransformation = CodeTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            shape = RoundedCornerShape(FinkiDimens.RadiusLg),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.primary,
                unfocusedTextColor = MaterialTheme.colorScheme.primary,
                errorTextColor = MaterialTheme.colorScheme.primary,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = x.focus,
                unfocusedBorderColor = x.border,
                errorBorderColor = x.danger,
                focusedPlaceholderColor = x.inkMuted,
                unfocusedPlaceholderColor = x.inkMuted,
                errorPlaceholderColor = x.inkMuted,
            ),
        )
        if (errorMessage != null) {
            Text(
                errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = x.danger,
                // Читачот на екран ја кажува грешката штом ќе се појави.
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Прикажува празно место по третата цифра. Во состојбата остануваат само цифрите. */
private val CodeTransformation = VisualTransformation { text ->
    val digits = text.text
    if (digits.length <= 3) {
        TransformedText(text, OffsetMapping.Identity)
    } else {
        TransformedText(
            AnnotatedString(digits.take(3) + " " + digits.drop(3)),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int) = if (offset <= 3) offset else offset + 1
                override fun transformedToOriginal(offset: Int) = if (offset <= 3) offset else offset - 1
            },
        )
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

@Composable
private fun EnterCodePreview(role: UserRole, code: String = "", error: String? = null) = FinkiTheme {
    EnterCodeScreen(role, code, error, {}, {}, {})
}

@Preview(name = "Внесете код – светла", widthDp = 390, heightDp = 844, showSystemUi = true)
@Preview(name = "Внесете код – темна", widthDp = 390, heightDp = 844, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Внесете код – голем фонт", widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun EnterCodeEmptyPreview() = EnterCodePreview(UserRole.Caregiver)

@Preview(name = "Внесете код – лекар, грешка", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun EnterCodeErrorPreview() =
    EnterCodePreview(UserRole.Doctor, "123456", "Кодот не е точен. Проверете го со лицето.")
