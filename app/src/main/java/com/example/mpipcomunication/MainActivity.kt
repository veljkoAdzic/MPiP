package com.example.mpipcomunication

import android.content.Context
import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.mpipcomunication.call.CallPeer
import com.example.mpipcomunication.call.demo.CallDemo
import com.example.mpipcomunication.call.demo.CallDemoViewModel
import com.example.mpipcomunication.call.ui.CallRoute
import com.example.mpipcomunication.call.ui.CallViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mpipcomunication.data.mock.MockAuthRepository
import com.example.mpipcomunication.data.mock.MockPerson
import com.example.mpipcomunication.data.mock.MockUser
import com.example.mpipcomunication.data.network.NetworkMonitor
import com.example.mpipcomunication.ui.screens.auth.LoginScreen
import com.example.mpipcomunication.ui.screens.auth.LoginUiState
import com.example.mpipcomunication.ui.screens.auth.RegisterScreen
import com.example.mpipcomunication.ui.screens.auth.RegisterUiState
import com.example.mpipcomunication.ui.screens.auth.UserRole
import com.example.mpipcomunication.ui.screens.chat.ChatScreen
import com.example.mpipcomunication.ui.screens.chat.ChatViewModel
import com.example.mpipcomunication.ui.screens.connect.ConnectCodeScreen
import com.example.mpipcomunication.ui.screens.connect.ConnectCodeViewModel
import com.example.mpipcomunication.ui.screens.connect.EnterCodeScreen
import com.example.mpipcomunication.ui.screens.connect.EnterCodeViewModel
import com.example.mpipcomunication.ui.screens.home.ElderHomeScreen
import com.example.mpipcomunication.ui.screens.home.ElderHomeViewModel
import com.example.mpipcomunication.ui.screens.home.CareHomeScreen
import com.example.mpipcomunication.ui.screens.home.CareHomeViewModel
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
private enum class DemoScreen { Login, Register, ConnectCode, EnterCode, CareHome, ElderHome, People, Messages, Chat, Settings, Call }

/**
 * Привремено: ги поврзува сите екрани со мок податоци (data/mock).
 * Секој екран има свој ViewModel, освен Login и Register, кои засега ја чуваат состојбата тука.
 * Постарото лице почнува на ElderHome, а негувателот и лекарот на CareHome.
 * Ќе се замени со вистинска навигација во следните чекори.
 */
@Composable
private fun AuthDemo() {
    var screen by rememberSaveable { mutableStateOf(DemoScreen.Login) }
    var connectFrom by rememberSaveable { mutableStateOf(DemoScreen.Login) } // од каде е отворен кодот
    var peopleFrom by rememberSaveable { mutableStateOf(DemoScreen.ElderHome) } // од каде е отворено „Мои луѓе“
    var chatPersonId by rememberSaveable { mutableStateOf("") } // со кого е отворен разговорот
    var login by remember { mutableStateOf(LoginUiState()) }
    var register by remember { mutableStateOf(RegisterUiState()) }
    val user by MockAuthRepository.currentUser.collectAsStateWithLifecycle()
    val role = user?.role ?: UserRole.Elder
    val home = if (role == UserRole.Elder) DemoScreen.ElderHome else DemoScreen.CareHome
    // Кај постарото лице разговорите се на „Пораки“, а кај другите на почетниот екран.
    val conversations = if (role == UserRole.Elder) DemoScreen.Messages else DemoScreen.CareHome
    val addPerson = if (role == UserRole.Elder) DemoScreen.ConnectCode else DemoScreen.EnterCode

    LaunchedEffect(Unit) {
        // Мок корисникот е само во меморија: ако Android ја затворил апликацијата, треба нова најава.
        if (user == null && screen != DemoScreen.Register) screen = DemoScreen.Login
    }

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
                        // Само постарото лице добива код за поврзување.
                        if (r.role == UserRole.Elder) {
                            connectFrom = DemoScreen.Login
                            screen = DemoScreen.ConnectCode
                        } else {
                            screen = DemoScreen.CareHome
                        }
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
                val loggedIn = MockAuthRepository.login(login.email, login.password)
                login = when {
                    login.email.isBlank() || login.password.isBlank() ->
                        login.copy(errorMessage = "Внесете е-пошта и лозинка.")
                    loggedIn == null ->
                        login.copy(errorMessage = "Погрешна е-пошта или лозинка.")
                    else -> {
                        screen = if (loggedIn.role == UserRole.Elder) DemoScreen.ElderHome else DemoScreen.CareHome
                        LoginUiState()
                    }
                }
            },
            onForgotPasswordClick = {},
            onRegisterClick = { screen = DemoScreen.Register },
        )

        DemoScreen.ConnectCode -> {
            val context = LocalContext.current
            val viewModel: ConnectCodeViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            BackHandler { screen = connectFrom }
            ConnectCodeScreen(
                state = state,
                onShareClick = { shareCode(context, state.formattedCode) },
                onDoneClick = { screen = DemoScreen.ElderHome },
                onBackClick = { screen = connectFrom },
            )
        }

        DemoScreen.EnterCode -> {
            val viewModel: EnterCodeViewModel = viewModel()
            val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
            val close = {
                viewModel.clear()
                screen = connectFrom
            }
            BackHandler(onBack = close)
            EnterCodeScreen(
                role = role,
                code = viewModel.code,
                errorMessage = errorMessage,
                onCodeChange = viewModel::onCodeChange,
                onConnectClick = { if (viewModel.onConnectClick()) screen = connectFrom },
                onBackClick = close,
            )
        }

        DemoScreen.CareHome -> {
            BackHandler { screen = DemoScreen.Login } // мок одјава
            // Секој корисник има свој ViewModel, за да не се види туѓа листа по нова најава.
            val viewModel: CareHomeViewModel = viewModel(key = "care-${user?.email}")
            val state by viewModel.state.collectAsStateWithLifecycle()
            CareHomeScreen(
                state = state,
                onConversationClick = {
                    chatPersonId = it.personId
                    screen = DemoScreen.Chat
                },
                onAddByCodeClick = {
                    connectFrom = DemoScreen.CareHome
                    screen = DemoScreen.EnterCode
                },
                onSettingsClick = { screen = DemoScreen.Settings },
            )
        }

        DemoScreen.ElderHome -> {
            BackHandler { screen = DemoScreen.Login } // мок одјава
            val context = LocalContext.current
            val viewModel: ElderHomeViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            val callViewModel: CallDemoViewModel = viewModel()
            var isDoctorMissing by rememberSaveable { mutableStateOf(false) }
            val call = { person: MockPerson ->
                callViewModel.start(
                    peer = CallPeer(person.id, person.fullName, person.role.label),
                    microphoneAllowed = readPermissionStatus(context).microphoneAllowed,
                )
                screen = DemoScreen.Call
            }
            ElderHomeScreen(
                state = state,
                onMessagesClick = { screen = DemoScreen.Messages },
                onPeopleClick = {
                    peopleFrom = DemoScreen.ElderHome
                    screen = DemoScreen.People
                },
                onSettingsClick = { screen = DemoScreen.Settings },
                onCallCaregiverClick = { viewModel.caregiver()?.let(call) },
                onCallDoctorClick = {
                    val doctor = viewModel.doctor()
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
                        connectFrom = DemoScreen.ElderHome
                        screen = DemoScreen.ConnectCode
                    },
                    onDismiss = { isDoctorMissing = false },
                )
            }
        }

        DemoScreen.People -> {
            val viewModel: PeopleViewModel = viewModel(key = "people-${user?.email}")
            val state by viewModel.state.collectAsStateWithLifecycle()
            BackHandler { screen = peopleFrom }
            PeopleScreen(
                state = state,
                onCallClick = {}, // повиците доаѓаат во подоцнежен чекор
                onRemoveClick = viewModel::onRemoveClick,
                onRemoveConfirm = viewModel::onRemoveConfirm,
                onRemoveDismiss = viewModel::onRemoveDismiss,
                onAddClick = {
                    connectFrom = DemoScreen.People
                    screen = addPerson
                },
                onBackClick = { screen = peopleFrom },
            )
        }

        DemoScreen.Messages -> {
            val viewModel: MessagesViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            BackHandler { screen = DemoScreen.ElderHome }
            MessagesScreen(
                state = state,
                onConversationClick = {
                    chatPersonId = it.personId
                    screen = DemoScreen.Chat
                },
                onAddPersonClick = {
                    connectFrom = DemoScreen.Messages
                    screen = DemoScreen.ConnectCode
                },
                onBackClick = { screen = DemoScreen.ElderHome },
            )
        }

        DemoScreen.Chat -> {
            val context = LocalContext.current
            // Секое лице има свој ViewModel, затоа key го содржи id-то.
            val viewModel: ChatViewModel = viewModel(key = "chat-$chatPersonId") {
                ChatViewModel(chatPersonId, NetworkMonitor(context.applicationContext))
            }
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel) { viewModel.onOpened() }
            BackHandler { screen = conversations }
            ChatScreen(
                state = state,
                draft = viewModel.draft,
                onDraftChange = viewModel::onDraftChange,
                onSendClick = viewModel::onSendClick,
                onQuickReplyClick = viewModel::onQuickReplyClick,
                onCallClick = {}, // повиците доаѓаат во подоцнежен чекор
                onBackClick = { screen = conversations },
            )
        }

        DemoScreen.Settings -> {
            val context = LocalContext.current
            val viewModel: SettingsViewModel = viewModel(key = "settings-${user?.email}")
            val state by viewModel.state.collectAsStateWithLifecycle()
            // Дозволите се читаат одново секогаш кога корисникот ќе се врати на екранот.
            LifecycleResumeEffect(viewModel) {
                viewModel.onPermissionsChecked(readPermissionStatus(context))
                onPauseOrDispose {}
            }
            BackHandler { screen = home }
            SettingsScreen(
                state = state,
                onPeopleClick = {
                    peopleFrom = DemoScreen.Settings
                    screen = DemoScreen.People
                },
                onNotificationsClick = rememberNotificationsClick(),
                onMicrophoneClick = rememberMicrophoneClick(),
                onLogoutClick = viewModel::onLogoutClick,
                onLogoutConfirm = {
                    viewModel.onLogoutConfirm()
                    screen = DemoScreen.Login
                },
                onLogoutDismiss = viewModel::onLogoutDismiss,
                onBackClick = { screen = home },
            )
        }

        DemoScreen.Call -> {
            val viewModel: CallDemoViewModel = viewModel()
            CallDemo(
                viewModel = viewModel,
                onAllowMicrophone = rememberMicrophoneClick(),
                onSendMessage = {
                    chatPersonId = viewModel.state.value.peer.id
                    screen = DemoScreen.Chat
                },
                onClose = { screen = home },
            )
        }
    }
}

/** Го отвора системскиот прозорец за споделување (Viber, SMS, е-пошта…). */
private fun shareCode(context: Context, code: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "Мојот код за поврзување во Близу е $code.")
    context.startActivity(Intent.createChooser(send, "Сподели го кодот"))
}
