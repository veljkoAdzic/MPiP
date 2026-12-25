package com.example.mpipcomunication.call.demo

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mpipcomunication.call.CallState
import com.example.mpipcomunication.call.ui.CallEndedScreen
import com.example.mpipcomunication.call.ui.CallPermission
import com.example.mpipcomunication.call.ui.CallWindow
import com.example.mpipcomunication.call.ui.OutgoingCallScreen
import com.example.mpipcomunication.call.ui.PermissionPanel
import com.example.mpipcomunication.call.ui.PermissionPrompt
import com.example.mpipcomunication.call.ui.PromptBackground
import com.example.mpipcomunication.call.ui.VideoCallScreen
import com.example.mpipcomunication.call.ui.VoiceCallScreen
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/**
 * Привремено: лажен повик со вистинските екрани, бидејќи луѓето се сè уште мок податоци.
 * Се започнува со [CallDemoViewModel.start]. Кога корисниците ќе бидат во Firebase,
 * се заменува со CallViewModel.startCall, а екраните ги црта CallRoute.
 */
@Composable
fun CallDemo(
    viewModel: CallDemoViewModel,
    onAllowMicrophone: () -> Unit,
    onSendMessage: () -> Unit,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // Штом дозволата е дадена (во прашањето или во поставките), повикот продолжува.
    LifecycleResumeEffect(viewModel) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            viewModel.onMicrophoneAllowed()
        }
        onPauseOrDispose {}
    }
    BackHandler {
        when (state.screen) {
            DemoScreen.Permission, DemoScreen.Ended -> onClose()
            else -> viewModel.hangUp()
        }
    }
    val isVideo = state.screen == DemoScreen.Video
    CallWindow(LocalActivity.current, darkBackground = isVideo, keepScreenOn = isVideo)
    FinkiTheme(darkTheme = isVideo) {
        Surface(Modifier.fillMaxSize()) {
            DemoContent(state, viewModel, onAllowMicrophone, onSendMessage, onClose)
        }
    }
}

@Composable
private fun DemoContent(
    state: DemoState,
    viewModel: CallDemoViewModel,
    onAllowMicrophone: () -> Unit,
    onSendMessage: () -> Unit,
    onClose: () -> Unit,
) {
    when (state.screen) {
        DemoScreen.Permission -> PermissionPanel(
            prompt = PermissionPrompt(CallPermission.Microphone),
            peer = state.peer,
            onAllow = onAllowMicrophone,
            onNotNow = onClose,
        ) {
            PromptBackground(CallState.Outgoing(state.peer), 0)
        }
        DemoScreen.Outgoing -> OutgoingCallScreen(state.peer, onHangUp = viewModel::hangUp)
        DemoScreen.Voice -> VoiceCallScreen(
            call = state.active,
            elapsedSeconds = state.seconds ?: 0,
            onToggleMic = viewModel::toggleMic,
            onToggleSpeaker = viewModel::toggleSpeaker,
            onToggleVideo = viewModel::toggleVideo,
            onHangUp = viewModel::hangUp,
        )
        DemoScreen.Video -> VideoCallScreen(
            call = state.active,
            elapsedSeconds = state.seconds ?: 0,
            eglContext = null,
            onToggleMic = viewModel::toggleMic,
            onToggleSpeaker = viewModel::toggleSpeaker,
            onToggleVideo = viewModel::toggleVideo,
            onHangUp = viewModel::hangUp,
            localVideoOn = true,
        )
        DemoScreen.Ended -> CallEndedScreen(
            call = state.ended,
            onCallAgain = viewModel::callAgain,
            onSendMessage = onSendMessage,
            onHome = onClose,
        )
    }
}
