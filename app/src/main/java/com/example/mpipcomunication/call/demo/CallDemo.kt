package com.example.mpipcomunication.call.demo

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mpipcomunication.call.CallState
import com.example.mpipcomunication.call.ui.CallEndedScreen
import com.example.mpipcomunication.call.ui.CallPermission
import com.example.mpipcomunication.call.ui.IncomingCallScreen
import com.example.mpipcomunication.call.ui.OutgoingCallScreen
import com.example.mpipcomunication.call.ui.PermissionPanel
import com.example.mpipcomunication.call.ui.PermissionPrompt
import com.example.mpipcomunication.call.ui.PromptBackground
import com.example.mpipcomunication.call.ui.VideoCallScreen
import com.example.mpipcomunication.call.ui.VoiceCallScreen
import com.example.mpipcomunication.ui.theme.FinkiOutlinedButton
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/**
 * Привремено: мок преглед на екраните 11–16, без вистински повик.
 * Ќе се замени со почетниот екран, од кој се повикува со CallViewModel.startCall.
 */
@Composable
fun CallDemo(viewModel: CallDemoViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.screen != DemoScreen.Menu) { viewModel.open(DemoScreen.Menu) }
    FinkiTheme(darkTheme = state.screen == DemoScreen.Video) {
        Surface(Modifier.fillMaxSize()) { DemoContent(state, viewModel) }
    }
}

@Composable
private fun DemoContent(state: DemoState, viewModel: CallDemoViewModel) {
    val context = LocalContext.current
    val openMenu = { viewModel.open(DemoScreen.Menu) }
    when (state.screen) {
        DemoScreen.Menu -> DemoMenu(viewModel::open)
        DemoScreen.Permission -> PermissionPanel(
            prompt = PermissionPrompt(CallPermission.Microphone),
            peer = state.peer,
            onAllow = viewModel::startOutgoing,
            onNotNow = openMenu,
        ) {
            PromptBackground(CallState.Outgoing(state.peer), 0)
        }
        DemoScreen.Outgoing -> OutgoingCallScreen(state.peer, onHangUp = openMenu)
        DemoScreen.Incoming -> IncomingCallScreen(state.peer, onAccept = viewModel::answer, onDecline = openMenu)
        DemoScreen.Voice, DemoScreen.Reconnecting -> VoiceCallScreen(
            call = state.active,
            elapsedSeconds = state.seconds,
            onToggleMic = viewModel::toggleMic,
            onToggleSpeaker = viewModel::toggleSpeaker,
            onToggleVideo = viewModel::toggleVideo,
            onHangUp = viewModel::hangUp,
        )
        DemoScreen.Video -> VideoCallScreen(
            call = state.active,
            elapsedSeconds = state.seconds,
            eglContext = null,
            onToggleMic = viewModel::toggleMic,
            onToggleSpeaker = viewModel::toggleSpeaker,
            onToggleVideo = viewModel::toggleVideo,
            onHangUp = viewModel::hangUp,
            localVideoOn = true,
        )
        DemoScreen.Ended -> CallEndedScreen(
            call = state.ended,
            onCallAgain = viewModel::startOutgoing,
            onSendMessage = { Toast.makeText(context, "Тука ќе се отворат пораките", Toast.LENGTH_SHORT).show() },
            onHome = openMenu,
        )
    }
}

@Composable
private fun DemoMenu(onOpen: (DemoScreen) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(FinkiDimens.Space5),
        verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space3),
    ) {
        Text("Екрани за повик", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Изберете екран. Копчињата водат на следниот, а „назад“ ве враќа тука.",
            style = MaterialTheme.typography.bodyMedium,
        )
        DemoScreen.entries.filter { it != DemoScreen.Menu }.forEach { screen ->
            FinkiOutlinedButton(screen.label, onClick = { onOpen(screen) }, modifier = Modifier.fillMaxWidth())
        }
    }
}
