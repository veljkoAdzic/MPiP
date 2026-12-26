package com.example.mpipcomunication.ui.screens.settings

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Што дозволил корисникот на телефонот. */
data class PermissionStatus(
    val notificationsEnabled: Boolean = false,
    val microphoneAllowed: Boolean = false,
)

/** Ја чита вистинската состојба од Android. */
fun readPermissionStatus(context: Context) = PermissionStatus(
    notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled(),
    microphoneAllowed = isGranted(context, Manifest.permission.RECORD_AUDIO),
)

/** Допир на „Известувања“: прашува за дозвола, а ако е веќе дадена ги отвора поставките за известувања. */
@Composable
fun rememberNotificationsClick(): () -> Unit = rememberPermissionClick(
    // Пред Android 13 известувањата немаат посебна дозвола.
    permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else null,
    openSettings = ::openNotificationSettings,
)

/** Допир на „Микрофон“: прашува за дозвола, а ако е веќе дадена ги отвора поставките на апликацијата. */
@Composable
fun rememberMicrophoneClick(): () -> Unit = rememberPermissionClick(
    permission = Manifest.permission.RECORD_AUDIO,
    openSettings = ::openAppSettings,
)

@Composable
private fun rememberPermissionClick(permission: String?, openSettings: (Context) -> Unit): () -> Unit {
    val activity = LocalActivity.current
    var hadRationale by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // По две одбивања Android повеќе не го прикажува прашањето, па останува само патот преку поставките.
        if (activity != null && permission != null && !granted && !hadRationale && !hasRationale(activity, permission)) {
            openSettings(activity)
        }
    }
    return {
        if (activity != null) {
            if (permission == null || isGranted(activity, permission)) {
                openSettings(activity)
            } else {
                hadRationale = hasRationale(activity, permission)
                launcher.launch(permission)
            }
        }
    }
}

private fun isGranted(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun hasRationale(activity: Activity, permission: String): Boolean =
    ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)

private fun openNotificationSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= 26) {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
        )
    } else {
        openAppSettings(context)
    }
}

private fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
    )
}
