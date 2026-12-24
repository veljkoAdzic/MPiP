package com.example.mpipcomunication.call.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.SurfaceTexture
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.webrtc.EglBase
import org.webrtc.EglRenderer
import org.webrtc.GlRectDrawer
import org.webrtc.VideoTrack
import java.util.concurrent.CountDownLatch

/** Приказ на видео што го исполнува целиот простор (вишокот се сече). */
@Composable
internal fun VideoView(
    track: VideoTrack,
    eglContext: EglBase.Context,
    modifier: Modifier = Modifier,
    mirror: Boolean = false,
) {
    key(track) {
        AndroidView(
            factory = { context ->
                WebRtcTextureView(context, eglContext, mirror).also { track.addSink(it.renderer) }
            },
            modifier = modifier,
            onRelease = { view ->
                // По крајот на повикот патеката е веќе ослободена и removeSink фрла исклучок.
                runCatching { track.removeSink(view.renderer) }
                view.renderer.release()
            },
        )
    }
}

/** TextureView, а не SurfaceView, за да може да има заоблени агли и да стои под Compose содржина. */
@SuppressLint("ViewConstructor")
private class WebRtcTextureView(
    context: Context,
    eglContext: EglBase.Context,
    mirror: Boolean,
) : TextureView(context), TextureView.SurfaceTextureListener {
    val renderer = EglRenderer("CallVideo").apply {
        init(eglContext, EglBase.CONFIG_PLAIN, GlRectDrawer())
        setMirror(mirror)
    }

    init {
        surfaceTextureListener = this
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        renderer.setLayoutAspectRatio(width.toFloat() / height)
        renderer.createEglSurface(surface)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        renderer.setLayoutAspectRatio(width.toFloat() / height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        val released = CountDownLatch(1)
        renderer.releaseEglSurface { released.countDown() }
        released.await()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
}
