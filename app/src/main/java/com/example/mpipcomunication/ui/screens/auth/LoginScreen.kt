package com.example.mpipcomunication.ui.screens.auth

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mpipcomunication.ui.theme.BlizuMark
import com.example.mpipcomunication.ui.theme.FinkiFooter
import com.example.mpipcomunication.ui.theme.FinkiOutlinedButton
import com.example.mpipcomunication.ui.theme.FinkiPrimaryButton
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
//import androidx.lifecycle.viewmodel.compose.viewModel

/** Податоците што ги прикажува екранот за најава. Подоцна ќе доаѓаат од ViewModel. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorMessage: String? = null,
    val isLoggedIn:Boolean = false
)

/** Екран за најава. Без состојба (stateless): сè доаѓа преку [state] и повиците. */
@Composable
fun LoginScreen(
    onForgotPasswordClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val x = FinkiTheme.extra
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FinkiDimens.Space5, vertical = FinkiDimens.Space6),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BlizuMark(Modifier.size(96.dp))
                Spacer(Modifier.height(FinkiDimens.Space3))
                Text(
                    "Добредојдовте",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(FinkiDimens.Space2))
                Text(
                    "Најавете се за да разговарате со вашите блиски, негуватели и лекари.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = x.inkMuted,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(FinkiDimens.Space6))

                Column(verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4)) {
                    AuthTextField(
                        label = "Е-пошта",
                        value = uiState.email,
                        onValueChange = viewModel::onEmailChange,
                        leadingIcon = Icons.Rounded.Email,
                        keyboardType = KeyboardType.Email,
                    )
                    AuthTextField(
                        label = "Лозинка",
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        imeAction = ImeAction.Done,
                        errorText = uiState.errorMessage,
                    )
                }

                TextButton(
                    onClick = onForgotPasswordClick,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text("Ја заборавивте лозинката?", style = MaterialTheme.typography.labelSmall, color = x.link)
                }

                Spacer(Modifier.height(FinkiDimens.Space4))

                FinkiPrimaryButton(
                    text = "Најави се",
                    onClick = {
                        viewModel.onLoginClick(onLoginSuccess)

                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(FinkiDimens.Space3))
                FinkiOutlinedButton(
                    text = "Креирај нова сметка",
                    onClick = onRegisterClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            FinkiFooter()
        }
    }
}

// ───────────────────────── Прегледи (Android Studio) ─────────────────────────

@Composable
private fun LoginPreviewContent(initial: LoginUiState = LoginUiState()) {
//    var state by remember { mutableStateOf(initial) }

//    LoginScreen(
//        state = state,
//        onEmailChange = { state = state.copy(email = it) },
//        onPasswordChange = { state = state.copy(password = it) },
//        onLoginClick = {},
//        onForgotPasswordClick = {},
//        onRegisterClick = {},
//    )
}

@Preview(name = "Најава – светла", widthDp = 360, heightDp = 800, showSystemUi = true)
@Preview(name = "Најава – темна", widthDp = 360, heightDp = 800, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginScreenPreview() = FinkiTheme {
    LoginPreviewContent()
}

@Preview(name = "Најава – грешка", widthDp = 360, heightDp = 800)
@Composable
private fun LoginScreenErrorPreview() = FinkiTheme {
    LoginPreviewContent(
        LoginUiState(
            email = "baba.mara@primer.mk",
            password = "123456",
            errorMessage = "Погрешна е-пошта или лозинка. Обидете се повторно.",
        ),
    )
}
