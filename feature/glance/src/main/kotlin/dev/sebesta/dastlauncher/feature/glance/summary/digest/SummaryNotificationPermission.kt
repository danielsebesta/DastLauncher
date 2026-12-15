package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/**
 * The runtime permission the summary notification needs on Android 13 and newer. Older versions need none, so
 * [request] answers at once there.
 */
@Stable
class SummaryNotificationPermission internal constructor(
    /** Whether the permission is in hand now; read again each time the screen resumes, for a grant made elsewhere. */
    val granted: Boolean,
    private val launch: () -> Unit,
) {
    /** Asks the system when it is not granted yet; the answer arrives at the `onResult` given to the remember call. */
    fun request() = launch()
}

/** Remembers the permission request. [onResult] gets true when the permission is granted, false when it is refused. */
@Composable
fun rememberSummaryNotificationPermission(onResult: (Boolean) -> Unit): SummaryNotificationPermission {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasNotificationPermission()) }
    val currentOnResult by rememberUpdatedState(onResult)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = context.hasNotificationPermission() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { result ->
        granted = result
        currentOnResult(result)
    }
    return remember(granted, launcher) {
        SummaryNotificationPermission(granted) {
            when {
                granted -> currentOnResult(true)

                // Below 13 the notification permission does not exist, so there is nothing to ask for.
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> currentOnResult(true)

                else -> launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

private fun Context.hasNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
