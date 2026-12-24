package com.example.mpipcomunication.call.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.BlizuApplication
import com.example.mpipcomunication.call.CallPeer
import com.example.mpipcomunication.call.CallState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CallPermission(val manifestName: String) {
    Microphone(Manifest.permission.RECORD_AUDIO),
    Camera(Manifest.permission.CAMERA),
}

/** Панелот „Дозволете микрофон“ (екран 11), односно истиот панел за камерата. */
data class PermissionPrompt(
    val permission: CallPermission,
    /** Системот повеќе не прашува; дозволата се дава само во поставките. */
    val needsSettings: Boolean = false,
)

data class CallUiState(
    val call: CallState = CallState.Idle,
    val elapsedSeconds: Long = 0,
    val prompt: PermissionPrompt? = null,
)

class CallViewModel(application: Application) : AndroidViewModel(application) {
    private val manager = (application as BlizuApplication).callManager

    private data class Pending(val prompt: PermissionPrompt, val outgoingTo: CallPeer? = null)

    private val callState: StateFlow<CallState> = manager?.state ?: MutableStateFlow(CallState.Idle)
    private val pending = MutableStateFlow<Pending?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val elapsedSeconds: Flow<Long> = callState
        .map { (it as? CallState.Active)?.connectedAt }
        .distinctUntilChanged()
        .flatMapLatest { connectedAt -> if (connectedAt == null) flowOf(0L) else ticker(connectedAt) }

    val uiState: StateFlow<CallUiState> = combine(callState, elapsedSeconds, pending) { call, elapsed, pending ->
        CallUiState(
            // Додека чекаме дозвола повикот не е почнат, но екранот веќе покажува кого повикуваме.
            call = pending?.outgoingTo?.let { CallState.Outgoing(it) } ?: call,
            elapsedSeconds = elapsed,
            prompt = pending?.prompt,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CallUiState())

    init {
        viewModelScope.launch {
            // Панелот нема смисла ако во меѓувреме повикот завршил или стигнал друг повик.
            callState.collect { state ->
                pending.update { current ->
                    when {
                        current == null -> null
                        current.outgoingTo != null -> current.takeIf { state is CallState.Idle || state is CallState.Ended }
                        current.prompt.permission == CallPermission.Camera -> current.takeIf { state is CallState.Active }
                        else -> current.takeIf { state is CallState.Incoming }
                    }
                }
            }
        }
    }

    /** Влезна точка за другите екрани: копчињата „Повикај“. */
    fun startCall(peer: CallPeer) {
        if (manager == null) {
            Log.e("CallViewModel", "Firebase is not configured")
            return
        }
        if (isGranted(CallPermission.Microphone)) {
            manager.startCall(peer)
        } else if (callState.value is CallState.Idle || callState.value is CallState.Ended) {
            pending.value = Pending(PermissionPrompt(CallPermission.Microphone), outgoingTo = peer)
        }
    }

    fun callAgain() {
        (callState.value as? CallState.Ended)?.let { startCall(it.peer) }
    }

    fun accept() {
        if (isGranted(CallPermission.Microphone)) {
            manager?.accept()
        } else {
            pending.value = Pending(PermissionPrompt(CallPermission.Microphone))
        }
    }

    fun toggleVideo() {
        val active = callState.value as? CallState.Active ?: return
        when {
            active.localVideo != null -> manager?.setVideoEnabled(false)
            isGranted(CallPermission.Camera) -> manager?.setVideoEnabled(true)
            else -> pending.value = Pending(PermissionPrompt(CallPermission.Camera))
        }
    }

    fun decline() = manager?.decline()
    fun hangUp() = manager?.hangUp()
    fun toggleMic() = manager?.toggleMic()
    fun toggleSpeaker() = manager?.toggleSpeaker()
    fun closeEnded() = manager?.dismissEnded()

    fun onPermissionResult(granted: Boolean, canAskAgain: Boolean) {
        if (granted) {
            continueIfGranted()
        } else {
            pending.update { it?.copy(prompt = it.prompt.copy(needsSettings = !canAskAgain)) }
        }
    }

    /** Се повикува и кога корисникот ќе се врати од поставките. */
    fun continueIfGranted() {
        val waiting = pending.value ?: return
        if (!isGranted(waiting.prompt.permission)) return
        pending.value = null
        when {
            waiting.outgoingTo != null -> manager?.startCall(waiting.outgoingTo)
            waiting.prompt.permission == CallPermission.Camera -> manager?.setVideoEnabled(true)
            else -> manager?.accept()
        }
    }

    /** „Не сега“. */
    fun dismissPrompt() {
        pending.value = null
    }

    private fun isGranted(permission: CallPermission) = ContextCompat.checkSelfPermission(
        getApplication(), permission.manifestName,
    ) == PackageManager.PERMISSION_GRANTED

    private fun ticker(connectedAt: Long): Flow<Long> = flow {
        while (true) {
            val elapsed = SystemClock.elapsedRealtime() - connectedAt
            emit(elapsed / 1000)
            delay(1000 - elapsed % 1000)
        }
    }
}
