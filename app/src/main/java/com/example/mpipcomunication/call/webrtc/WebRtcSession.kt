package com.example.mpipcomunication.call.webrtc

import android.content.Context
import com.example.mpipcomunication.BuildConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.MediaStreamTrack
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.RtpTransceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Тешките WebRTC објекти, по еден примерок за целата апликација. */
class WebRtcEngine(val context: Context) {
    val eglBase: EglBase by lazy { EglBase.create() }

    val factory: PeerConnectionFactory by lazy {
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context).createInitializationOptions(),
        )
        PeerConnectionFactory.builder()
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglBase.eglBaseContext))
            .createPeerConnectionFactory()
    }

    /** Камерата и затворањето блокираат, па одат една по друга надвор од главната нишка. */
    val worker: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1)

    val iceServers: List<PeerConnection.IceServer> = buildList {
        add(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer())
        if (BuildConfig.TURN_URL.isNotEmpty()) {
            add(
                PeerConnection.IceServer.builder(BuildConfig.TURN_URL)
                    .setUsername(BuildConfig.TURN_USERNAME)
                    .setPassword(BuildConfig.TURN_PASSWORD)
                    .createIceServer(),
            )
        }
    }
}

/**
 * Една врска меѓу два телефона. Звукот и видеото имаат линија во SDP од самиот почеток,
 * па вклучувањето на камерата не бара нов договор (renegotiation).
 */
class WebRtcSession(private val engine: WebRtcEngine) {
    sealed interface Event {
        data class LocalCandidate(val candidate: IceCandidate) : Event
        data class Connection(val state: PeerConnection.PeerConnectionState) : Event
    }

    /** Настаните доаѓаат од нишка на WebRTC; каналот ги чува додека некој не ги прочита. */
    val events = Channel<Event>(Channel.UNLIMITED)

    private val peerConnection: PeerConnection
    private val audioSource: AudioSource = engine.factory.createAudioSource(MediaConstraints())
    private val audioTrack: AudioTrack = engine.factory.createAudioTrack("audio", audioSource)
    private var videoTransceiver: RtpTransceiver? = null
    private var camera: Camera? = null
    private var closed = false

    init {
        val config = PeerConnection.RTCConfiguration(engine.iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            // Нови кандидати кога телефонот ќе премине од Wi-Fi на мобилен интернет.
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }
        peerConnection = checkNotNull(engine.factory.createPeerConnection(config, Observer())) {
            "PeerConnection could not be created"
        }
    }

    val remoteVideoTrack: VideoTrack?
        get() = videoTransceiver?.receiver?.track() as? VideoTrack

    fun setMicEnabled(enabled: Boolean) {
        audioTrack.setEnabled(enabled)
    }

    /** Повикувач: понуда, или нова понуда со [iceRestart] кога врската ќе се прекине. */
    suspend fun createOffer(iceRestart: Boolean = false): String {
        if (videoTransceiver == null) {
            val sendReceive = RtpTransceiver.RtpTransceiverInit(RtpTransceiver.RtpTransceiverDirection.SEND_RECV)
            peerConnection.addTransceiver(audioTrack, sendReceive)
            videoTransceiver =
                peerConnection.addTransceiver(MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO, sendReceive)
        }
        val constraints = MediaConstraints().apply {
            if (iceRestart) mandatory.add(MediaConstraints.KeyValuePair("IceRestart", "true"))
        }
        val offer = createDescription { peerConnection.createOffer(it, constraints) }
        setDescription { peerConnection.setLocalDescription(it, offer) }
        return offer.description
    }

    /** Повикан: ја прима понудата. */
    suspend fun applyOffer(sdp: String) {
        val offer = SessionDescription(SessionDescription.Type.OFFER, sdp)
        setDescription { peerConnection.setRemoteDescription(it, offer) }
        if (videoTransceiver != null) return
        peerConnection.transceivers.forEach { transceiver ->
            transceiver.setDirection(RtpTransceiver.RtpTransceiverDirection.SEND_RECV)
            when (transceiver.mediaType) {
                MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO -> transceiver.sender.setTrack(audioTrack, false)
                MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO -> videoTransceiver = transceiver
                else -> Unit
            }
        }
    }

    suspend fun createAnswer(): String {
        val answer = createDescription { peerConnection.createAnswer(it, MediaConstraints()) }
        setDescription { peerConnection.setLocalDescription(it, answer) }
        return answer.description
    }

    suspend fun applyAnswer(sdp: String) {
        val answer = SessionDescription(SessionDescription.Type.ANSWER, sdp)
        setDescription { peerConnection.setRemoteDescription(it, answer) }
    }

    fun addRemoteCandidate(candidate: IceCandidate) {
        peerConnection.addIceCandidate(candidate)
    }

    /** Ја пушта камерата; враќа null ако телефонот нема камера. */
    suspend fun startCamera(): VideoTrack? = withContext(engine.worker) {
        if (closed) return@withContext null
        val active = camera ?: createCamera()?.also { camera = it } ?: return@withContext null
        active.capturer.startCapture(1280, 720, 24)
        videoTransceiver?.sender?.setTrack(active.track, false)
        active.track
    }

    suspend fun stopCamera() = withContext(engine.worker) {
        if (closed) return@withContext
        videoTransceiver?.sender?.setTrack(null, false)
        camera?.capturer?.stopCapture()
        Unit
    }

    suspend fun close() = withContext(engine.worker) {
        if (closed) return@withContext
        closed = true
        camera?.run {
            capturer.stopCapture()
            capturer.dispose()
        }
        peerConnection.dispose()
        camera?.run {
            track.dispose()
            source.dispose()
            textureHelper.dispose()
        }
        audioTrack.dispose()
        audioSource.dispose()
        events.close()
        Unit
    }

    private class Camera(
        val capturer: CameraVideoCapturer,
        val textureHelper: SurfaceTextureHelper,
        val source: VideoSource,
        val track: VideoTrack,
    )

    private fun createCamera(): Camera? {
        val enumerator = Camera2Enumerator(engine.context)
        val name = enumerator.deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
            ?: enumerator.deviceNames.firstOrNull()
            ?: return null
        val capturer = enumerator.createCapturer(name, null)
        val helper = SurfaceTextureHelper.create("CameraThread", engine.eglBase.eglBaseContext)
        val source = engine.factory.createVideoSource(false)
        capturer.initialize(helper, engine.context, source.capturerObserver)
        return Camera(capturer, helper, source, engine.factory.createVideoTrack("video", source))
    }

    private suspend fun createDescription(block: (SdpObserver) -> Unit): SessionDescription =
        suspendCancellableCoroutine { continuation ->
            block(object : SdpObserver {
                override fun onCreateSuccess(description: SessionDescription) = continuation.resume(description)
                override fun onCreateFailure(error: String?) =
                    continuation.resumeWithException(IllegalStateException("SDP: $error"))
                override fun onSetSuccess() = Unit
                override fun onSetFailure(error: String?) = Unit
            })
        }

    private suspend fun setDescription(block: (SdpObserver) -> Unit): Unit =
        suspendCancellableCoroutine { continuation ->
            block(object : SdpObserver {
                override fun onSetSuccess() = continuation.resume(Unit)
                override fun onSetFailure(error: String?) =
                    continuation.resumeWithException(IllegalStateException("SDP: $error"))
                override fun onCreateSuccess(description: SessionDescription?) = Unit
                override fun onCreateFailure(error: String?) = Unit
            })
        }

    private inner class Observer : PeerConnection.Observer {
        override fun onIceCandidate(candidate: IceCandidate) {
            events.trySend(Event.LocalCandidate(candidate))
        }

        override fun onConnectionChange(newState: PeerConnection.PeerConnectionState) {
            events.trySend(Event.Connection(newState))
        }

        override fun onSignalingChange(state: PeerConnection.SignalingState?) = Unit
        override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) = Unit
        override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
        override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) = Unit
        override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) = Unit
        override fun onAddStream(stream: MediaStream?) = Unit
        override fun onRemoveStream(stream: MediaStream?) = Unit
        override fun onDataChannel(channel: DataChannel?) = Unit
        override fun onRenegotiationNeeded() = Unit
        override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) = Unit
    }
}
