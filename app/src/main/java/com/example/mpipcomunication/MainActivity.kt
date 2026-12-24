package com.example.mpipcomunication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.mpipcomunication.call.demo.CallDemo
import com.example.mpipcomunication.call.ui.CallRoute
import com.example.mpipcomunication.call.ui.CallViewModel
import com.example.mpipcomunication.data.mock.MockAuthRepository
import com.example.mpipcomunication.data.mock.MockUser
import com.example.mpipcomunication.ui.screens.auth.LoginScreen
import com.example.mpipcomunication.ui.screens.auth.LoginUiState
import com.example.mpipcomunication.ui.screens.auth.RegisterScreen
import com.example.mpipcomunication.ui.screens.auth.RegisterUiState
import com.example.mpipcomunication.ui.theme.FinkiSplashScreen
import kotlinx.coroutines.delay
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

class MainActivity : ComponentActivity() {
    private val callViewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinkiTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(1500) // привремено: подоцна ќе трае додека навистина се вчитува
                    showSplash = false
                }
                if (showSplash) FinkiSplashScreen() else AuthDemo()
                // Последно, за да биде над сите други екрани.
                CallRoute(callViewModel)
            }
        }
    }
}

/** Привремени екрани. Ќе се заменат со типизирана навигација во Compose подоцна. */
private enum class DemoScreen { Login, Register, Home }

/**
 * Привремено: ги поврзува Login, Register и Home со мок податоци (MockAuthRepository).
 * Ќе се замени со вистинска навигација и ViewModel во следните чекори.
 */
@Composable
private fun AuthDemo() {
    var screen by rememberSaveable { mutableStateOf(DemoScreen.Login) }
    var login by remember { mutableStateOf(LoginUiState()) }
    var register by remember { mutableStateOf(RegisterUiState()) }

    when (screen) {
        DemoScreen.Register -> {
            BackHandler { screen = DemoScreen.Login }
            RegisterScreen(
                state = register,
                onRoleSelect = { register = register.copy(role = it) },
                onFullNameChange = { register = register.copy(fullName = it) },
                onEmailChange = { register = register.copy(email = it) },
                onPhoneChange = { register = register.copy(phone = it) },
                onPasswordChange = { register = register.copy(password = it, passwordError = null) },
                onConfirmPasswordChange = { register = register.copy(confirmPassword = it, passwordError = null) },
                onRegisterClick = {
                    val r = register
                    val error = when {
                        r.role == null -> "Изберете улога."
                        r.fullName.isBlank() || r.email.isBlank() || r.phone.isBlank() || r.password.isBlank() ->
                            "Пополнете ги сите полиња."
                        r.password != r.confirmPassword -> "Лозинките не се совпаѓаат."
                        else -> MockAuthRepository.register(
                            MockUser(r.fullName, r.email, r.phone, r.password, r.role),
                        )
                    }
                    if (error != null) {
                        register = r.copy(passwordError = error)
                    } else {
                        register = RegisterUiState()
                        screen = DemoScreen.Home
                    }
                },
                onBackClick = { screen = DemoScreen.Login },
                onLoginClick = { screen = DemoScreen.Login },
            )
        }

        DemoScreen.Login -> LoginScreen(
            state = login,
            onEmailChange = { login = login.copy(email = it, errorMessage = null) },
            onPasswordChange = { login = login.copy(password = it, errorMessage = null) },
            onLoginClick = {
                login = when {
                    login.email.isBlank() || login.password.isBlank() ->
                        login.copy(errorMessage = "Внесете е-пошта и лозинка.")
                    MockAuthRepository.login(login.email, login.password) == null ->
                        login.copy(errorMessage = "Погрешна е-пошта или лозинка.")
                    else -> {
                        screen = DemoScreen.Home
                        LoginUiState()
                    }
                }
            },
            onForgotPasswordClick = {},
            onRegisterClick = { screen = DemoScreen.Register },
        )

        DemoScreen.Home -> {
            BackHandler { screen = DemoScreen.Login } // мок одјава
            CallDemo() // привремено наместо HomeScreen()
        }
    }
}
