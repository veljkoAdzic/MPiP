package com.example.mpipcomunication

import android.app.Application
import android.util.Log
import com.example.mpipcomunication.call.CallAudio
import com.example.mpipcomunication.call.CallManager
import com.example.mpipcomunication.call.data.CallSignaling
import com.example.mpipcomunication.call.webrtc.WebRtcEngine
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BlizuApplication : Application() {
    /** null додека во `app/` нема google-services.json. */
    var callManager: CallManager? = null
        private set

    val webRtcEngine by lazy { WebRtcEngine(this) }

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            Log.e("Blizu", "Firebase is not configured: add app/google-services.json. Calls are unavailable.")
            return
        }
        callManager = CallManager(
            context = this,
            signaling = CallSignaling(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance()),
            engine = webRtcEngine,
            audio = CallAudio(this),
        ).also { it.start() }
    }
}
