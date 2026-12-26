package com.example.mpipcomunication.call.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.call.CallPeer
import com.example.mpipcomunication.call.CallState
import com.example.mpipcomunication.call.EndReason
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DemoScreen { Permission, Outgoing, Voice, Video, Ended }

data class DemoState(
    val peer: CallPeer = CallPeer(id = "", name = "", role = ""),
    val screen: DemoScreen = DemoScreen.Permission,
    /** null додека лицето не се јави. */
    val seconds: Long? = null,
    val micOn: Boolean = true,
    val speakerOn: Boolean = false,
) {
    val active: CallState.Active
        get() = CallState.Active(peer = peer, connectedAt = 0, micOn = micOn, speakerOn = speakerOn)

    val ended: CallState.Ended get() = CallState.Ended(peer, EndReason.HungUp, seconds)
}

/** Лажен повик: без Firebase, WebRTC, звук и камера. */
class CallDemoViewModel : ViewModel() {
    private val _state = MutableStateFlow(DemoState())
    val state: StateFlow<DemoState> = _state.asStateFlow()

    private var job: Job? = null

    /** Нов повик до [peer]. Без дозвола за микрофон прво се прикажува панелот за дозвола. */
    fun start(peer: CallPeer, microphoneAllowed: Boolean) {
        _state.value = DemoState(peer)
        go(if (microphoneAllowed) DemoScreen.Outgoing else DemoScreen.Permission)
    }

    fun onMicrophoneAllowed() {
        if (_state.value.screen == DemoScreen.Permission) go(DemoScreen.Outgoing)
    }

    fun callAgain() = start(_state.value.peer, microphoneAllowed = true)

    fun toggleVideo() = go(if (_state.value.screen == DemoScreen.Video) DemoScreen.Voice else DemoScreen.Video)

    fun toggleMic() = _state.update { it.copy(micOn = !it.micOn) }
    fun toggleSpeaker() = _state.update { it.copy(speakerOn = !it.speakerOn) }

    fun hangUp() = go(DemoScreen.Ended)

    private fun go(screen: DemoScreen) {
        _state.update { it.copy(screen = screen) }
        job?.cancel()
        job = when (screen) {
            DemoScreen.Outgoing -> viewModelScope.launch {
                delay(4_000) // Лицето „се јавува“ по 4 секунди.
                _state.update { it.copy(seconds = 0) }
                go(DemoScreen.Voice)
            }
            DemoScreen.Voice, DemoScreen.Video -> viewModelScope.launch {
                while (true) {
                    delay(1_000)
                    _state.update { it.copy(seconds = (it.seconds ?: 0) + 1) }
                }
            }
            DemoScreen.Permission, DemoScreen.Ended -> null
        }
    }
}
