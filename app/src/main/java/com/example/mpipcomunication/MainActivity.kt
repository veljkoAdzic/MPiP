package com.example.mpipcomunication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.mpipcomunication.call.CallPeer
import com.example.mpipcomunication.call.demo.CallDemo
import com.example.mpipcomunication.call.demo.CallDemoViewModel
import com.example.mpipcomunication.call.ui.CallRoute
import com.example.mpipcomunication.call.ui.CallViewModel
import com.example.mpipcomunication.data.mock.MockPerson
import com.example.mpipcomunication.data.network.NetworkMonitor
import com.example.mpipcomunication.ui.screens.auth.LoginScreen
import com.example.mpipcomunication.ui.screens.auth.LoginViewModel
import com.example.mpipcomunication.ui.screens.auth.RegisterScreen
import com.example.mpipcomunication.ui.screens.auth.RegisterViewModel
import com.example.mpipcomunication.ui.screens.auth.UserRole
import com.example.mpipcomunication.ui.screens.chat.ChatScreen
import com.example.mpipcomunication.ui.screens.chat.ChatViewModel
import com.example.mpipcomunication.ui.screens.connect.ConnectCodeScreen
import com.example.mpipcomunication.ui.screens.connect.ConnectCodeViewModel
import com.example.mpipcomunication.ui.screens.connect.EnterCodeScreen
import com.example.mpipcomunication.ui.screens.connect.EnterCodeViewModel
import com.example.mpipcomunication.ui.screens.home.CareHomeScreen
import com.example.mpipcomunication.ui.screens.home.CareHomeViewModel
import com.example.mpipcomunication.ui.screens.home.ElderHomeScreen
import com.example.mpipcomunication.ui.screens.home.ElderHomeViewModel
import com.example.mpipcomunication.ui.screens.messages.MessagesScreen
import com.example.mpipcomunication.ui.screens.messages.MessagesViewModel
import com.example.mpipcomunication.ui.screens.people.PeopleScreen
import com.example.mpipcomunication.ui.screens.people.PeopleViewModel
import com.example.mpipcomunication.ui.screens.settings.SettingsScreen
import com.example.mpipcomunication.ui.screens.settings.SettingsViewModel
import com.example.mpipcomunication.ui.screens.settings.readPermissionStatus
import com.example.mpipcomunication.ui.screens.settings.rememberMicrophoneClick
import com.example.mpipcomunication.ui.screens.settings.rememberNotificationsClick
import com.example.mpipcomunication.ui.theme.FinkiConfirmDialog
import com.example.mpipcomunication.ui.theme.FinkiSplashScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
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
                if (showSplash) FinkiSplashScreen() else AppNavigation()
                // Последно, за да биде над сите други екрани.
//                CallRoute(callViewModel)
            }
        }
    }
}

@Serializable private data object LoadingRoute : NavKey
@Serializable private data object LoginRoute : NavKey
@Serializable private data object RegisterRoute : NavKey
@Serializable private data object CareHomeRoute : NavKey
@Serializable private data object ElderHomeRoute : NavKey
@Serializable private data object ConnectCodeRoute : NavKey
@Serializable private data object EnterCodeRoute : NavKey
@Serializable private data object PeopleRoute : NavKey
@Serializable private data object MessagesRoute : NavKey
@Serializable private data class ChatRoute(val personId: String) : NavKey
@Serializable private data object CallDemoRoute : NavKey
@Serializable private data object SettingsRoute : NavKey

private fun homeFor(role: UserRole): NavKey =
    if (role == UserRole.Elder) ElderHomeRoute else CareHomeRoute

@Composable
private fun AppNavigation() {
    val authRepository = AppContainer.authRepository
    var savedRole by rememberSaveable { mutableStateOf<UserRole?>(null) }
    val role = savedRole ?: UserRole.Elder
    val backStack = rememberNavBackStack(
        if (authRepository.isLoggedIn) LoadingRoute else LoginRoute
    )
    // Shared by ElderHome and the call screen, so it is created outside the entries
    val callDemoViewModel: CallDemoViewModel = viewModel()

    fun navigate(route: NavKey) {
        backStack.add(route)
    }

    fun back() {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    fun resetTo(route: NavKey) {
        backStack.add(route)
        while (backStack.size > 1) backStack.removeAt(0)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { back() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<LoadingRoute> {
                LaunchedEffect(Unit) {
                    try {
                        val loaded = authRepository.currentRole()
                        savedRole = loaded
                        resetTo(homeFor(loaded))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        authRepository.logout()
                        resetTo(LoginRoute)
                    }
                }
                FinkiSplashScreen()
            }

            entry<LoginRoute> {
                LoginScreen(
                    viewModel = viewModel<LoginViewModel>(),
                    onForgotPasswordClick = {},
                    onRegisterClick = { navigate(RegisterRoute) },
                    onLoginSuccess = { resetTo(LoadingRoute) },
                )
            }

            entry<RegisterRoute> {
                val vm: RegisterViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                val success by vm.success.collectAsStateWithLifecycle()
                LaunchedEffect(success) {
                    val newRole = state.role
                    if (success && newRole != null) {
                        savedRole = newRole
                        resetTo(homeFor(newRole))
                        if (newRole == UserRole.Elder) navigate(ConnectCodeRoute)
                    }
                }
                RegisterScreen(
                    viewModel = vm,
                    onRegisterClick = vm::register,
                    onBackClick = { back() },
                    onLoginClick = { back() },
                )
            }

            entry<ConnectCodeRoute> {
                val context = LocalContext.current
                val vm: ConnectCodeViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                ConnectCodeScreen(
                    state = state,
                    onShareClick = { shareCode(context, state.formattedCode) },
                    onDoneClick = { resetTo(ElderHomeRoute) },
                    onBackClick = { back() },
                )
            }

            entry<EnterCodeRoute> {
                val vm: EnterCodeViewModel = viewModel()
                val errorMessage by vm.errorMessage.collectAsStateWithLifecycle()
                EnterCodeScreen(
                    role = role,
                    code = vm.code,
                    errorMessage = errorMessage,
                    onCodeChange = vm::onCodeChange,
                    onConnectClick = { if (vm.onConnectClick()) back() },
                    onBackClick = { back() },
                )
            }

            entry<CareHomeRoute> {
                val vm: CareHomeViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                CareHomeScreen(
                    state = state,
                    onConversationClick = { navigate(ChatRoute(it.personId)) },
                    onAddByCodeClick = { navigate(EnterCodeRoute) },
                    onSettingsClick = { navigate(SettingsRoute) },
                )
            }

            entry<ElderHomeRoute> {
                val context = LocalContext.current
                val vm: ElderHomeViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                var isDoctorMissing by rememberSaveable { mutableStateOf(false) }
                val call = { person: MockPerson ->
                    callDemoViewModel.start(
                        peer = CallPeer(person.id, person.fullName, person.role.label),
                        microphoneAllowed = readPermissionStatus(context).microphoneAllowed,
                    )
                    navigate(CallDemoRoute)
                }
                ElderHomeScreen(
                    state = state,
                    onMessagesClick = { navigate(MessagesRoute) },
                    onPeopleClick = { navigate(PeopleRoute) },
                    onSettingsClick = { navigate(SettingsRoute) },
                    onCallCaregiverClick = { vm.caregiver()?.let(call) },
                    onCallDoctorClick = {
                        val doctor = vm.doctor()
                        if (doctor == null) isDoctorMissing = true else call(doctor)
                    },
                )
                if (isDoctorMissing) {
                    FinkiConfirmDialog(
                        title = "Немате поврзан лекар",
                        body = "Дајте му го вашиот код на лекарот за да се поврзете.",
                        confirmText = "Покажи код",
                        onConfirm = {
                            isDoctorMissing = false
                            navigate(ConnectCodeRoute)
                        },
                        onDismiss = { isDoctorMissing = false },
                    )
                }
            }

            entry<PeopleRoute> {
                val vm: PeopleViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                PeopleScreen(
                    state = state,
                    onCallClick = {}, // повиците доаѓаат во подоцнежен чекор
                    onRemoveClick = vm::onRemoveClick,
                    onRemoveConfirm = vm::onRemoveConfirm,
                    onRemoveDismiss = vm::onRemoveDismiss,
                    onAddClick = {
                        navigate(if (role == UserRole.Elder) ConnectCodeRoute else EnterCodeRoute)
                    },
                    onBackClick = { back() },
                )
            }

            entry<MessagesRoute> {
                val vm: MessagesViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                MessagesScreen(
                    state = state,
                    onConversationClick = { navigate(ChatRoute(it.personId)) },
                    onAddPersonClick = { navigate(ConnectCodeRoute) },
                    onBackClick = { back() },
                )
            }

            entry<ChatRoute> { route ->
                val context = LocalContext.current
                val vm: ChatViewModel = viewModel {
                    ChatViewModel(route.personId, NetworkMonitor(context.applicationContext))
                }
                val state by vm.state.collectAsStateWithLifecycle()
                LaunchedEffect(vm) { vm.onOpened() }
                ChatScreen(
                    state = state,
                    draft = vm.draft,
                    onDraftChange = vm::onDraftChange,
                    onSendClick = vm::onSendClick,
                    onQuickReplyClick = vm::onQuickReplyClick,
                    onCallClick = {}, // повиците доаѓаат во подоцнежен чекор
                    onBackClick = { back() },
                )
            }

            entry<SettingsRoute> {
                val context = LocalContext.current
                val vm: SettingsViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                LifecycleResumeEffect(vm) {
                    vm.onPermissionsChecked(readPermissionStatus(context))
                    onPauseOrDispose {}
                }
                SettingsScreen(
                    state = state,
                    onPeopleClick = { navigate(PeopleRoute) },
                    onNotificationsClick = rememberNotificationsClick(),
                    onMicrophoneClick = rememberMicrophoneClick(),
                    onLogoutClick = vm::onLogoutClick,
                    onLogoutConfirm = {
                        vm.onLogoutConfirm()
                        authRepository.logout()
                        savedRole = null
                        resetTo(LoginRoute)
                    },
                    onLogoutDismiss = vm::onLogoutDismiss,
                    onBackClick = { back() },
                )
            }

            // TODO Connect Properly
            entry<CallDemoRoute> {
                CallDemo(
                    viewModel = callDemoViewModel,
                    onAllowMicrophone = rememberMicrophoneClick(),
                    onSendMessage = {
                        val personId = callDemoViewModel.state.value.peer.id
                        back()
                        navigate(ChatRoute(personId))
                    },
                    onClose = { back() },
                )
            }
        },
    )
}

/** Го отвора системскиот прозорец за споделување (Viber, SMS, е-пошта…). */
private fun shareCode(context: Context, code: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "Мојот код за поврзување во Близу е $code.")
    context.startActivity(Intent.createChooser(send, "Сподели го кодот"))
}