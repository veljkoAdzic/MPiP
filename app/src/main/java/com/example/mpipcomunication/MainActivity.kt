package com.example.mpipcomunication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.mpipcomunication.data.auth.AuthRepository
import com.example.mpipcomunication.call.demo.CallDemo
import com.example.mpipcomunication.call.demo.CallDemoViewModel
import com.example.mpipcomunication.call.ui.CallRoute
import com.example.mpipcomunication.call.ui.CallViewModel
import com.example.mpipcomunication.data.mock.MockAuthRepository
import com.example.mpipcomunication.data.mock.MockUser
import com.example.mpipcomunication.ui.screens.auth.LoginScreen
import com.example.mpipcomunication.ui.screens.auth.LoginUiState
import com.example.mpipcomunication.ui.screens.auth.LoginViewModel
import com.example.mpipcomunication.ui.screens.auth.RegisterScreen
import com.example.mpipcomunication.ui.screens.auth.RegisterUiState
import com.example.mpipcomunication.ui.screens.auth.RegisterViewModel
import com.example.mpipcomunication.ui.screens.home.HomeScreen
import com.example.mpipcomunication.ui.theme.FinkiSplashScreen
import kotlinx.coroutines.delay
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme
import kotlinx.serialization.Serializable
import kotlin.collections.listOf

class MainActivity : ComponentActivity() {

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
                if (showSplash) FinkiSplashScreen() else AppNavigation()
            }
        }
    }
}

@Serializable
private data object LoginRoute : NavKey
@Serializable private data object RegisterRoute : NavKey
@Serializable private data object HomeRoute : NavKey

@Serializable private data object CallRouteId : NavKey

@Composable
private fun AppNavigation() {
    val backStack = rememberNavBackStack(
        if (AppContainer.authRepository.isLoggedIn)
            HomeRoute else LoginRoute
        )

    // Go to a screen and clear everything behind it
    fun resetTo(route: NavKey) {
        backStack.add(route)
        while (backStack.size > 1) backStack.removeAt(0)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<LoginRoute> {
                LoginScreen(
                    viewModel = viewModel<LoginViewModel>(),
                    onForgotPasswordClick = {},
                    onRegisterClick = { backStack.add(RegisterRoute) },
                    onLoginSuccess = { resetTo(HomeRoute) },
                )
            }
            entry<RegisterRoute> {
                val vm = viewModel<RegisterViewModel>()
                val state by vm.state.collectAsStateWithLifecycle()
                val success by vm.success.collectAsStateWithLifecycle()
                LaunchedEffect(success) { if (success) resetTo(HomeRoute) }

                RegisterScreen(
                    viewModel = vm,
                    onRegisterClick = vm::register,
                    onBackClick = { backStack.removeLastOrNull() },
                    onLoginClick = { backStack.removeLastOrNull() },
                )
            }
            entry<HomeRoute> { HomeScreen({ backStack.add(CallRouteId) }, onLogoutClicked = { AppContainer.authRepository.logout() }) }

            entry<CallRouteId> {
//                val callViewModel = viewModel<CallViewModel>()
                val callDemoViewModel = viewModel<CallDemoViewModel>()
//                CallRoute(callViewModel)
                CallDemo( callDemoViewModel )
            }
        },
    )
}
