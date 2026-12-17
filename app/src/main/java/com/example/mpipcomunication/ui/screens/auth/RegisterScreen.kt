package com.example.mpipcomunication.ui.screens.auth

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.mpipcomunication.ui.theme.FinkiFooter
import com.example.mpipcomunication.ui.theme.FinkiPrimaryButton
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/** Податоците што ги прикажува екранот за регистрација. Подоцна ќе доаѓаат од ViewModel. */
data class RegisterUiState(
    val role: UserRole? = null,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordError: String? = null,
)

/** Екран за регистрација: избор на улога + лични податоци. Stateless. */
@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onRoleSelect: (UserRole) -> Unit,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val x = FinkiTheme.extra
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            // Горна лента со „Назад“
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FinkiDimens.Space2, vertical = FinkiDimens.Space2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClick, modifier = Modifier.size(FinkiDimens.TargetMin)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = x.link,
                        modifier = Modifier.size(FinkiDimens.IconMd),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FinkiDimens.Space5)
                    .padding(bottom = FinkiDimens.Space6),
            ) {
                Text(
                    "Креирај сметка",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(FinkiDimens.Space2))
                Text(
                    "Пополнете ги податоците. Ова го правите само еднаш.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = x.inkMuted,
                )

                // 1. Улога
                Spacer(Modifier.height(FinkiDimens.Space5))
                SectionTitle("Кој сте вие?")
                Spacer(Modifier.height(FinkiDimens.Space3))
                Column(
                    Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
                ) {
                    UserRole.entries.forEach { role ->
                        RoleOption(
                            role = role,
                            icon = role.icon(),
                            selected = state.role == role,
                            onClick = { onRoleSelect(role) },
                        )
                    }
                }

                // 2. Лични податоци
                Spacer(Modifier.height(FinkiDimens.Space6))
                SectionTitle("Ваши податоци")
                Spacer(Modifier.height(FinkiDimens.Space3))
                Column(verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4)) {
                    AuthTextField(
                        label = "Име и презиме",
                        value = state.fullName,
                        onValueChange = onFullNameChange,
                        leadingIcon = Icons.Rounded.Person,
                    )
                    AuthTextField(
                        label = "Е-пошта",
                        value = state.email,
                        onValueChange = onEmailChange,
                        leadingIcon = Icons.Rounded.Email,
                        keyboardType = KeyboardType.Email,
                    )
                    AuthTextField(
                        label = "Телефон",
                        value = state.phone,
                        onValueChange = onPhoneChange,
                        leadingIcon = Icons.Rounded.Phone,
                        keyboardType = KeyboardType.Phone,
                    )
                    AuthTextField(
                        label = "Лозинка",
                        value = state.password,
                        onValueChange = onPasswordChange,
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                    )
                    AuthTextField(
                        label = "Повторете ја лозинката",
                        value = state.confirmPassword,
                        onValueChange = onConfirmPasswordChange,
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        imeAction = ImeAction.Done,
                        errorText = state.passwordError,
                    )
                }

                Spacer(Modifier.height(FinkiDimens.Space6))
                FinkiPrimaryButton(
                    text = "Регистрирај се",
                    onClick = onRegisterClick,
                    enabled = state.role != null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(FinkiDimens.Space2))
                AuthSwitchPrompt(
                    question = "Веќе имате сметка?",
                    action = "Најави се",
                    onClick = onLoginClick,
                )
            }
            FinkiFooter()
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

private fun UserRole.icon() = when (this) {
    UserRole.Elder -> Icons.Rounded.Face
    UserRole.Caregiver -> Icons.Rounded.Favorite
    UserRole.Doctor -> Icons.Rounded.AddCircle
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

@Composable
private fun RegisterPreviewContent(initial: RegisterUiState = RegisterUiState()) {
    var s by remember { mutableStateOf(initial) }
    RegisterScreen(
        state = s,
        onRoleSelect = { s = s.copy(role = it) },
        onFullNameChange = { s = s.copy(fullName = it) },
        onEmailChange = { s = s.copy(email = it) },
        onPhoneChange = { s = s.copy(phone = it) },
        onPasswordChange = { s = s.copy(password = it) },
        onConfirmPasswordChange = { s = s.copy(confirmPassword = it) },
        onRegisterClick = {},
        onBackClick = {},
        onLoginClick = {},
    )
}

@Preview(name = "Регистрација – светла", widthDp = 360, heightDp = 1400)
@Preview(name = "Регистрација – темна", widthDp = 360, heightDp = 1400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegisterScreenPreview() = FinkiTheme {
    RegisterPreviewContent(RegisterUiState(role = UserRole.Elder, fullName = "Мара Петровска"))
}

@Preview(name = "Регистрација – празна", widthDp = 360, heightDp = 800, showSystemUi = true)
@Composable
private fun RegisterScreenEmptyPreview() = FinkiTheme {
    RegisterPreviewContent()
}
