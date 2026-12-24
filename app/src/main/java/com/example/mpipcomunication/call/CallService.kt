package com.example.mpipcomunication.call

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import com.example.mpipcomunication.BlizuApplication
import com.example.mpipcomunication.MainActivity
import com.example.mpipcomunication.R

/** Ги држи микрофонот и камерата активни кога апликацијата е во позадина за време на повик. */
class CallService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotificationManagerCompat.from(this).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("Повици")
                .build(),
        )
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(intent?.getStringExtra(EXTRA_NAME))
            .setContentText("Повикот е во тек")
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()

        val type = when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.R -> 0
            intent?.getBooleanExtra(EXTRA_CAMERA, false) == true ->
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            else -> ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        }
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
        } catch (e: RuntimeException) {
            // Системот одбива ако апликацијата веќе не е на екранот; повикот сепак продолжува.
            Log.w("CallService", "Foreground not allowed", e)
        }
        return START_NOT_STICKY
    }

    /** Корисникот ја тргнал апликацијата од неодамнешните: тоа е крај на повикот. */
    override fun onTaskRemoved(rootIntent: Intent?) {
        (application as BlizuApplication).callManager?.hangUp()
    }

    companion object {
        private const val CHANNEL = "calls"
        private const val NOTIFICATION_ID = 1
        private const val EXTRA_NAME = "name"
        private const val EXTRA_CAMERA = "camera"

        fun start(context: Context, peerName: String, camera: Boolean) {
            val intent = Intent(context, CallService::class.java)
                .putExtra(EXTRA_NAME, peerName)
                .putExtra(EXTRA_CAMERA, camera)
            try {
                context.startService(intent)
            } catch (e: IllegalStateException) {
                Log.w("CallService", "Service not started from background", e)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, CallService::class.java))
        }
    }
}
