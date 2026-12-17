package com.example.mpipcomunication.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Улогите во апликацијата. Засега само за изборот при регистрација. */
enum class UserRole(val label: String, val description: String) {
    Elder("Постаро лице", "Ги користам пораките и повиците"),
    Caregiver("Негувател", "Се грижам за блиско лице"),
    Doctor("Лекар", "Следам пациенти"),
}

/** Големо поле за внес со наслов над полето и порака за грешка под него. */
@Composable
fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    isPassword: Boolean = false,
    errorText: String? = null,
) {
    val x = FinkiTheme.extra
    var visible by remember { mutableStateOf(false) }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space2)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = FinkiDimens.TargetMin),
            textStyle = MaterialTheme.typography.bodyLarge,
            singleLine = true,
            isError = errorText != null,
            leadingIcon = leadingIcon?.let { icon ->
                { Icon(icon, contentDescription = null, modifier = Modifier.size(FinkiDimens.IconMd)) }
            },
            trailingIcon = if (isPassword) {
                {
                    TextButton(onClick = { visible = !visible }) {
                        Text(
                            if (visible) "Скриј" else "Прикажи",
                            style = MaterialTheme.typography.labelSmall,
                            color = x.link,
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction,
            ),
            shape = RoundedCornerShape(FinkiDimens.RadiusMd),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = x.focus,
                unfocusedBorderColor = x.border,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedLeadingIconColor = x.link,
                unfocusedLeadingIconColor = x.inkMuted,
                errorBorderColor = x.danger,
            ),
        )
        if (errorText != null) {
            Text(errorText, style = MaterialTheme.typography.bodySmall, color = x.danger)
        }
    }
}

/** Картичка за избор на улога (радио-копче во облик на голема плочка). */
@Composable
fun RoleOption(
    role: UserRole,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val x = FinkiTheme.extra
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .semantics { stateDescription = if (selected) "Избрано" else "Не е избрано" },
        shape = RoundedCornerShape(FinkiDimens.RadiusMd),
        color = if (selected) x.statusOkBg else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (selected) 3.dp else 2.dp, if (selected) MaterialTheme.colorScheme.primary else x.border),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = FinkiDimens.TargetLarge)
                .padding(horizontal = FinkiDimens.Space4, vertical = FinkiDimens.Space3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
        ) {
            Icon(icon, contentDescription = null, tint = x.link, modifier = Modifier.size(FinkiDimens.IconLg))
            Column(Modifier.weight(1f)) {
                Text(role.label, style = MaterialTheme.typography.titleMedium)
                Text(role.description, style = MaterialTheme.typography.bodySmall, color = x.inkMuted)
            }
            if (selected) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(FinkiDimens.IconMd),
                )
            }
        }
    }
}

/** Текст + линк во ист ред, на пр. „Немаш сметка? Регистрирај се“. */
@Composable
fun AuthSwitchPrompt(
    question: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(question, style = MaterialTheme.typography.bodyMedium, color = FinkiTheme.extra.inkMuted)
        TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(action, style = MaterialTheme.typography.labelMedium, color = FinkiTheme.extra.link)
        }
    }
}

