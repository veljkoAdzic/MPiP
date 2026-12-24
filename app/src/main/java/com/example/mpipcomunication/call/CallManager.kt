package com.example.mpipcomunication.call

import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.example.mpipcomunication.call.data.CallDocument
import com.example.mpipcomunication.call.data.CallSignaling
import com.example.mpipcomunication.call.data.CallStatus
import com.example.mpipcomunication.call.data.RemoteCandidate
import com.example.mpipcomunication.call.webrtc.WebRtcEngine
import com.example.mpipcomunication.call.webrtc.WebRtcSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import org.webrtc.PeerConnection.PeerConnectionState

/**
 * Го води повикот од ѕвонење до крај. Живее колку и апликацијата, за повикот да продолжи
 * и кога екранот ќе се заврти или затвори. Сè се извршува на главната нишка.
 */
class CallManager(
    private val context: Context,
    private val signaling: CallSignaling,
    private val engine: WebRtcEngine,
    private val audio: CallAudio,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow<CallState>(CallState.Idle)
    val state: StateFlow<CallState> = _state.asStateFlow()

    private var current: OngoingCall? = null

    private class OngoingCall(val id: String, val peer: CallPeer, val isCaller: Boolean, val scope: CoroutineScope) {
        val negotiation = Mutex()
        var document: CallDocument? = null
        var session: WebRtcSession? = null
        var accepted = false

        /** Ревизија на нашите кандидати и последната применета ревизија од другата страна. */
        var localRevision = 0L
        var appliedRevision = 0L
        val pendingCandidates = mutableListOf<RemoteCandidate>()

        var reconnectJob: Job? = null
        var videoJob: Job? = null
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun start() {
        scope.launch {
            signaling.userId
                .flatMapLatest { uid -> if (uid == null) emptyFlow() else signaling.observeIncoming(uid) }
                .retryWhen { cause, _ ->
                    Log.w(TAG, "Listening for calls failed", cause)
                    delay(5_000)
                    true
                }
                .collect(::onIncomingCalls)
        }
    }

    // ───────────────────────── Акции на корисникот ─────────────────────────

    /** Дозволата за микрофон мора веќе да е дадена. */
    fun startCall(peer: CallPeer) {
        if (current != null) return
        val call = newCall(signaling.newCallId(), peer, isCaller = true)
        _state.value = CallState.Outgoing(peer)
        startMedia()
        audio.startRingback()
        updateProximity()

        call.launchSafely {
            val session = openSession(call)
            call.localRevision = 1
            val offer = session.createOffer()
            withTimeoutOrNull(CREATE_TIMEOUT) { signaling.createCall(call.id, peer, offer) }
                ?: return@launchSafely finish(call, EndReason.ConnectionLost)
            call.launchSafely { handleSessionEvents(call, session) }
            call.launchSafely { signaling.observeRemoteCandidates(call.id, true).collect { onCandidate(call, it) } }
            call.launchSafely {
                delay(RING_TIMEOUT)
                if (_state.value is CallState.Outgoing) finish(call, EndReason.NoAnswer)
            }
            signaling.observeCall(call.id).collect { onDocument(call, it) }
        }
    }

    /** Дозволата за микрофон мора веќе да е дадена. */
    fun accept() {
        val call = current ?: return
        val document = call.document ?: return
        if (_state.value !is CallState.Incoming) return
        call.accepted = true
        audio.stopRinging()
        startMedia()
        becomeActive(call)

        call.launchSafely {
            val session = openSession(call)
            call.launchSafely { handleSessionEvents(call, session) }
            call.launchSafely { signaling.observeRemoteCandidates(call.id, false).collect { onCandidate(call, it) } }
            answerOffer(call, document)
        }
    }

    fun decline() {
        val call = current ?: return
        if (_state.value is CallState.Incoming) finish(call, EndReason.Declined, CallStatus.Declined)
    }

    fun hangUp() {
        current?.let { finish(it, EndReason.HungUp) }
    }

    /** Го затвора екранот „Повикот заврши“. */
    fun dismissEnded() {
        if (_state.value is CallState.Ended) _state.value = CallState.Idle
    }

    fun toggleMic() {
        val active = _state.value as? CallState.Active ?: return
        current?.session?.setMicEnabled(!active.micOn)
        updateActive { it.copy(micOn = !active.micOn) }
    }

    fun toggleSpeaker() {
        val active = _state.value as? CallState.Active ?: return
        setSpeaker(!active.speakerOn)
    }

    /** За вклучување, дозволата за камера мора веќе да е дадена. */
    fun setVideoEnabled(enabled: Boolean) {
        val call = current ?: return
        val session = call.session ?: return
        if (_state.value !is CallState.Active || call.videoJob?.isActive == true) return
        call.videoJob = call.scope.launch {
            try {
                if (enabled) {
                    CallService.start(context, call.peer.name, camera = true)
                    val track = session.startCamera() ?: return@launch
                    updateActive { it.copy(localVideo = track) }
                    // Телефонот се држи пред лицето, па слушалката не е доволно гласна.
                    setSpeaker(true)
                } else {
                    updateActive { it.copy(localVideo = null) }
                    session.stopCamera()
                    CallService.start(context, call.peer.name, camera = false)
                }
                signaling.setVideo(call.id, call.isCaller, enabled)
                updateProximity()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Камерата може да е зафатена; разговорот продолжува само со звук.
                Log.w(TAG, "Camera failed", e)
            }
        }
    }

    // ───────────────────────── Сигнализација ─────────────────────────

    private fun onIncomingCalls(ringing: List<CallDocument>) {
        for (document in ringing) {
            if (document.id == current?.id) continue
            val age = System.currentTimeMillis() - (document.createdAtMillis ?: continue)
            if (age > STALE_CALL) continue
            if (current != null) {
                signaling.setStatus(document.id, CallStatus.Busy)
                continue
            }
            val call = newCall(document.id, document.caller, isCaller = false)
            call.document = document
            _state.value = CallState.Incoming(document.caller)
            audio.startRinging()
            call.launchSafely {
                delay(RING_TIMEOUT + CREATE_TIMEOUT)
                if (!call.accepted) finish(call, EndReason.NoAnswer)
            }
            call.launchSafely { signaling.observeCall(call.id).collect { onDocument(call, it) } }
        }
    }

    private suspend fun onDocument(call: OngoingCall, document: CallDocument) {
        call.document = document
        when (document.status) {
            CallStatus.Declined -> return finish(call, EndReason.Declined, notify = null)
            CallStatus.Busy -> return finish(call, EndReason.Busy, notify = null)
            CallStatus.Ended -> return finish(call, EndReason.HungUp, notify = null)
            CallStatus.Ringing -> return
            CallStatus.Accepted -> Unit
        }
        if (call.isCaller) applyAnswer(call, document) else answerOffer(call, document)

        val remoteVideoOn = if (call.isCaller) document.calleeVideo else document.callerVideo
        updateActive { it.copy(remoteVideo = if (remoteVideoOn) call.session?.remoteVideoTrack else null) }
    }

    private suspend fun applyAnswer(call: OngoingCall, document: CallDocument) = call.negotiation.withLock {
        val session = call.session ?: return@withLock
        val answer = document.answer ?: return@withLock
        // Одговор на постара понуда: веќе е пратена нова.
        if (document.answerRevision != call.localRevision || document.answerRevision <= call.appliedRevision) {
            return@withLock
        }
        session.applyAnswer(answer)
        call.appliedRevision = document.answerRevision
        flushCandidates(call)
        if (!call.accepted) {
            call.accepted = true
            audio.stopRingback()
            becomeActive(call)
        }
    }

    private suspend fun answerOffer(call: OngoingCall, document: CallDocument) = call.negotiation.withLock {
        val session = call.session ?: return@withLock
        if (!call.accepted || document.offerRevision <= call.appliedRevision) return@withLock
        session.applyOffer(document.offer)
        call.localRevision = document.offerRevision
        call.appliedRevision = document.offerRevision
        val answer = session.createAnswer()
        signaling.sendAnswer(call.id, answer, document.offerRevision)
        flushCandidates(call)
    }

    private fun onCandidate(call: OngoingCall, candidate: RemoteCandidate) {
        call.pendingCandidates += candidate
        flushCandidates(call)
    }

    /** Кандидат може да стигне пред својот SDP; тогаш чека. */
    private fun flushCandidates(call: OngoingCall) {
        val session = call.session ?: return
        val ready = call.pendingCandidates.filter { it.revision <= call.appliedRevision }
        call.pendingCandidates.removeAll(ready)
        ready.forEach { session.addRemoteCandidate(it.candidate) }
    }

    // ───────────────────────── Врска ─────────────────────────

    private suspend fun handleSessionEvents(call: OngoingCall, session: WebRtcSession) {
        for (event in session.events) {
            when (event) {
                is WebRtcSession.Event.LocalCandidate ->
                    signaling.sendCandidate(call.id, call.isCaller, event.candidate, call.localRevision)
                is WebRtcSession.Event.Connection -> onConnection(call, event.state)
            }
        }
    }

    private fun onConnection(call: OngoingCall, connection: PeerConnectionState) {
        when (connection) {
            PeerConnectionState.CONNECTED -> {
                call.reconnectJob?.cancel()
                call.reconnectJob = null
                updateActive {
                    it.copy(connectedAt = it.connectedAt ?: SystemClock.elapsedRealtime(), reconnecting = false)
                }
            }
            PeerConnectionState.DISCONNECTED, PeerConnectionState.FAILED -> {
                updateActive { it.copy(reconnecting = it.connectedAt != null) }
                if (call.reconnectJob == null) call.reconnectJob = call.launchSafely { reconnect(call) }
            }
            else -> Unit
        }
    }

    /** Повикувачот праќа нова понуда на секои 10 секунди; повиканиот само одговара. */
    private suspend fun reconnect(call: OngoingCall) {
        delay(2_000) // Кратките прекини WebRTC ги поправа сам.
        withTimeoutOrNull(RECONNECT_TIMEOUT) {
            while (true) {
                if (call.isCaller) {
                    call.negotiation.withLock {
                        val session = call.session ?: return@withLock
                        call.localRevision++
                        val offer = session.createOffer(iceRestart = true)
                        signaling.sendOffer(call.id, offer, call.localRevision)
                    }
                }
                delay(10_000)
            }
        }
        finish(call, EndReason.ConnectionLost)
    }

    // ───────────────────────── Состојба ─────────────────────────

    private fun newCall(id: String, peer: CallPeer, isCaller: Boolean) =
        OngoingCall(id, peer, isCaller, CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))
            .also { current = it }

    private fun openSession(call: OngoingCall) = WebRtcSession(engine).also { call.session = it }

    private fun startMedia() {
        audio.startCall()
        current?.let { CallService.start(context, it.peer.name, camera = false) }
    }

    private fun becomeActive(call: OngoingCall) {
        _state.value = CallState.Active(call.peer)
        updateProximity()
        call.launchSafely {
            delay(CONNECT_TIMEOUT)
            if ((_state.value as? CallState.Active)?.connectedAt == null) finish(call, EndReason.ConnectionLost)
        }
    }

    private fun setSpeaker(on: Boolean) {
        audio.setSpeaker(on)
        updateActive { it.copy(speakerOn = on) }
        updateProximity()
    }

    private fun updateProximity() {
        val state = _state.value
        audio.setProximityLock(
            state is CallState.Outgoing ||
                (state is CallState.Active && !state.speakerOn && state.localVideo == null && state.remoteVideo == null),
        )
    }

    private fun updateActive(change: (CallState.Active) -> CallState.Active) {
        val before = _state.value
        _state.update { if (it is CallState.Active) change(it) else it }
        val after = _state.value
        if (before is CallState.Active && after is CallState.Active && before.remoteVideo != after.remoteVideo) {
            updateProximity()
        }
    }

    private fun finish(call: OngoingCall, reason: EndReason, notify: CallStatus? = CallStatus.Ended) {
        if (current !== call) return
        current = null
        if (notify != null) signaling.setStatus(call.id, notify)
        audio.stop()
        CallService.stop(context)

        val connectedAt = (_state.value as? CallState.Active)?.connectedAt
        _state.value = if (_state.value is CallState.Incoming) {
            CallState.Idle
        } else {
            CallState.Ended(
                peer = call.peer,
                reason = reason,
                durationSeconds = connectedAt?.let { (SystemClock.elapsedRealtime() - it) / 1000 },
            )
        }
        val session = call.session
        call.session = null
        if (session != null) {
            scope.launch {
                runCatching { session.close() }.onFailure { Log.w(TAG, "Closing the session failed", it) }
            }
        }
        call.scope.cancel()
    }

    private fun OngoingCall.launchSafely(block: suspend CoroutineScope.() -> Unit): Job = scope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Call failed", e)
            finish(this@launchSafely, EndReason.Failed)
        }
    }

    private companion object {
        const val TAG = "CallManager"
        const val CREATE_TIMEOUT = 15_000L
        const val RING_TIMEOUT = 45_000L
        const val CONNECT_TIMEOUT = 40_000L
        const val RECONNECT_TIMEOUT = 45_000L

        /** Толеранција и за неточен часовник на телефонот. */
        const val STALE_CALL = 120_000L
    }
}
