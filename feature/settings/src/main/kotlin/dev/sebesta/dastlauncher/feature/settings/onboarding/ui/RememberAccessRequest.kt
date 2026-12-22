package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessState

@Composable
internal fun rememberAccessRequest(
    onGrant: () -> Unit,
    onRefuse: (kind: AccessKind, asksInSettings: Boolean) -> Unit,
): (AccessState) -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val granted by rememberUpdatedState(onGrant)
    val refused by rememberUpdatedState(onRefuse)
    var asked by rememberSaveable { mutableStateOf<AccessKind?>(null) }
    val dialog = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        val kind = asked ?: return@rememberLauncherForActivityResult
        val permission = kind.permission ?: return@rememberLauncherForActivityResult
        if (isGranted) {
            granted()
        } else {
            refused(kind, activity?.shouldShowRequestPermissionRationale(permission) != true)
        }
    }
    return { access ->
        val permission = access.kind.permission
        when {
            permission == null -> context.openFirst(accessPages(context, access.kind))

            access.asksInSettings -> context.openFirst(listOf(NotificationAccessPages.appInfo(context)))

            else -> {
                asked = access.kind
                dialog.launch(permission)
            }
        }
    }
}

private val AccessKind.permission: String?
    get() = when (this) {
        AccessKind.Calendar -> Manifest.permission.READ_CALENDAR

        AccessKind.Bluetooth -> if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.S
        ) {
            Manifest.permission.BLUETOOTH_CONNECT
        } else {
            null
        }

        AccessKind.Notifications, AccessKind.Usage -> null
    }

private fun accessPages(context: Context, kind: AccessKind): List<Intent> = when (kind) {
    AccessKind.Usage -> listOf(
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, "package:${context.packageName}".toUri()),
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS),
    )

    else -> listOf(NotificationAccessPages.access(context), Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
}

internal fun Context.openFirst(pages: List<Intent>) {
    (pages + Intent(Settings.ACTION_SETTINGS)).firstOrNull { page ->
        try {
            startActivity(page)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
