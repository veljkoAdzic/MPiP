package com.example.mpipcomunication.call.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.app.ActivityCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mpipcomunication.BlizuApplication
import com.example.mpipcomunication.call.CallPeer
import com.example.mpipcomunication.call.CallState
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

/**
 * Екраните 11–16. Се става над останатата содржина на апликацијата и не црта ништо кога нема повик.
 * Повик се започнува со [CallViewModel.startCall].
 */
@Composable
fun CallRoute(
    viewModel: CallViewModel,
    onSendMessage: ((CallPeer) -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val call = state.call
    val peer = call.peerOrNull() ?: return
    val activity = LocalActivity.current
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val permission = viewModel.uiState.value.prompt?.permission
        val canAskAgain = activity != null && permission != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission.manifestName)
        viewModel.onPermissionResult(granted, canAskAgain)
    }
    LifecycleResumeEffect(viewModel) {
        viewModel.continueIfGranted()
        onPauseOrDispose {}
    }

    BackHandler {
        when {
            state.prompt != null -> viewModel.dismissPrompt()
            call is CallState.Ended -> viewModel.closeEnded()
            // Повикот продолжува во позадина.
            else -> activity?.moveTaskToBack(true)
        }
    }

    val showsVideo = call is CallState.Active && (call.localVideo != null || call.remoteVideo != null)
    CallWindow(activity, darkBackground = showsVideo, keepScreenOn = showsVideo)

    // Екраните за повик се светли според дизајнот; темен е само видео-повикот.
    // Surface ги задржува допирите, за да не стигнат до екранот одоздола.
    FinkiTheme(darkTheme = showsVideo) { Surface(Modifier.fillMaxSize()) {
        val prompt = state.prompt
        if (prompt == null) {
            CallScreen(state, viewModel, onSendMessage)
        } else {
            PermissionPanel(
                prompt = prompt,
                peer = peer,
                onAllow = {
                    if (prompt.needsSettings) {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null),
                            ),
                        )
                    } else {
                        permissionLauncher.launch(prompt.permission.manifestName)
                    }
                },
                onNotNow = viewModel::dismissPrompt,
            ) {
                PromptBackground(call, state.elapsedSeconds)
            }
        }
    } }
}

@Composable
private fun CallScreen(state: CallUiState, viewModel: CallViewModel, onSendMessage: ((CallPeer) -> Unit)?) {
    when (val call = state.call) {
        CallState.Idle -> Unit
        is CallState.Outgoing -> OutgoingCallScreen(call.peer, onHangUp = { viewModel.hangUp() })
        is CallState.Incoming -> IncomingCallScreen(
            peer = call.peer,
            onAccept = viewModel::accept,
            onDecline = { viewModel.decline() },
        )
        is CallState.Active -> if (call.localVideo != null || call.remoteVideo != null) {
            val application = LocalContext.current.applicationContext as BlizuApplication
            VideoCallScreen(
                call = call,
                elapsedSeconds = state.elapsedSeconds,
                eglContext = application.webRtcEngine.eglBase.eglBaseContext,
                onToggleMic = { viewModel.toggleMic() },
                onToggleSpeaker = { viewModel.toggleSpeaker() },
                onToggleVideo = viewModel::toggleVideo,
                onHangUp = { viewModel.hangUp() },
            )
        } else {
            VoiceCallScreen(
                call = call,
                elapsedSeconds = state.elapsedSeconds,
                onToggleMic = { viewModel.toggleMic() },
                onToggleSpeaker = { viewModel.toggleSpeaker() },
                onToggleVideo = viewModel::toggleVideo,
                onHangUp = { viewModel.hangUp() },
            )
        }
        is CallState.Ended -> CallEndedScreen(
            call = call,
            onCallAgain = viewModel::callAgain,
            onSendMessage = onSendMessage?.let { send ->
                {
                    viewModel.closeEnded()
                    send(call.peer)
                }
            },
            onHome = { viewModel.closeEnded() },
        )
    }
}

/** Иконите на статусната лента и будниот екран, само додека се гледа повикот. */
@Composable
internal fun CallWindow(activity: Activity?, darkBackground: Boolean, keepScreenOn: Boolean) {
    val view = LocalView.current
    DisposableEffect(activity, darkBackground, keepScreenOn) {
        val bars = activity?.let { WindowCompat.getInsetsController(it.window, view) }
        val previousStatus = bars?.isAppearanceLightStatusBars
        val previousNavigation = bars?.isAppearanceLightNavigationBars
        bars?.isAppearanceLightStatusBars = !darkBackground
        bars?.isAppearanceLightNavigationBars = !darkBackground
        view.keepScreenOn = keepScreenOn
        onDispose {
            if (previousStatus != null) bars.isAppearanceLightStatusBars = previousStatus
            if (previousNavigation != null) bars.isAppearanceLightNavigationBars = previousNavigation
            view.keepScreenOn = false
        }
    }
}

private fun CallState.peerOrNull(): CallPeer? = when (this) {
    CallState.Idle -> null
    is CallState.Outgoing -> peer
    is CallState.Incoming -> peer
    is CallState.Active -> peer
    is CallState.Ended -> peer
}
