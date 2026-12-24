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

enum class DemoScreen(val label: String) {
    Menu("Мени"),
    Permission("11 · Дозвола за микрофон"),
    Outgoing("11 · Повикување"),
    Incoming("12 · Дојдовен повик"),
    Voice("13 · Разговор"),
    Reconnecting("14 · Слаб интернет"),
    Video("15 · Видео"),
    Ended("16 · Крај"),
}

data class DemoState(
    val screen: DemoScreen = DemoScreen.Menu,
    val seconds: Long = DESIGN_SECONDS,
    val micOn: Boolean = true,
    val speakerOn: Boolean = false,
) {
    val peer = CallPeer(id = "demo", name = "Ана Петрова", role = "Негувател")

    val active: CallState.Active
        get() = CallState.Active(
            peer = peer,
            connectedAt = 0,
            reconnecting = screen == DemoScreen.Reconnecting,
            micOn = micOn,
            speakerOn = speakerOn,
        )

    val ended: CallState.Ended get() = CallState.Ended(peer, EndReason.HungUp, seconds)

    companion object {
        /** 02:14, како во дизајнот. */
        const val DESIGN_SECONDS = 134L
    }
}

/** Лажен повик: без Firebase, WebRTC, микрофон и камера. */
class CallDemoViewModel : ViewModel() {
    private val _state = MutableStateFlow(DemoState())
    val state: StateFlow<DemoState> = _state.asStateFlow()

    private var job: Job? = null

    /** Од менито: екранот се отвора со вредностите од дизајнот. */
    fun open(screen: DemoScreen) {
        _state.value = DemoState(screen)
        onScreenChanged()
    }

    fun startOutgoing() = go(DemoScreen.Outgoing)

    /** Прифатен повик: тајмерот почнува од нула. */
    fun answer() {
        _state.update { it.copy(seconds = 0) }
        go(DemoScreen.Voice)
    }

    fun toggleVideo() = go(if (_state.value.screen == DemoScreen.Video) DemoScreen.Voice else DemoScreen.Video)

    fun toggleMic() = _state.update { it.copy(micOn = !it.micOn) }
    fun toggleSpeaker() = _state.update { it.copy(speakerOn = !it.speakerOn) }

    fun hangUp() = go(DemoScreen.Ended)

    private fun go(screen: DemoScreen) {
        _state.update { it.copy(screen = screen) }
        onScreenChanged()
    }

    private fun onScreenChanged() {
        job?.cancel()
        job = when (_state.value.screen) {
            DemoScreen.Outgoing -> viewModelScope.launch {
                delay(4_000) // „Ана“ се јавува по 4 секунди.
                answer()
            }
            DemoScreen.Voice, DemoScreen.Video -> viewModelScope.launch {
                while (true) {
                    delay(1_000)
                    _state.update { it.copy(seconds = it.seconds + 1) }
                }
            }
            else -> null
        }
    }
}
