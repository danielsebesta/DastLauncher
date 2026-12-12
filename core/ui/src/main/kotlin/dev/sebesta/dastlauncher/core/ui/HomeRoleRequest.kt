package dev.sebesta.dastlauncher.core.ui

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import dev.sebesta.dastlauncher.data.homerole.RequestHomeRole

/**
 * Asks to make DastLauncher the home app: the system's home-role dialog, or the system's default-home-app screen when
 * this device cannot show the dialog (onboarding spec rule 3). The same screen is where a system that has stopped
 * showing the dialog sends the user (rule 4).
 *
 * Neither screen reports an answer, so the role is read again on the next start and resume (rule 11). Callers that
 * count declined requests need [onReturn], which runs when the dialog closes.
 *
 * @param onReturn called after the system's dialog returns, whatever the answer was.
 */
@Composable
fun rememberHomeRoleRequest(onReturn: () -> Unit = {}): () -> Unit {
    val context = LocalContext.current
    val currentOnReturn by rememberUpdatedState(onReturn)
    val dialog = rememberLauncherForActivityResult(RequestHomeRole()) { currentOnReturn() }
    return {
        if (context.canShowHomeRoleDialog()) {
            try {
                dialog.launch(Unit)
            } catch (_: ActivityNotFoundException) {
                context.openHomeAppSettings()
            }
        } else {
            context.openHomeAppSettings()
        }
    }
}

/** Opens the system's default-home-app screen, where the user picks the home app. */
fun Context.openHomeAppSettings() {
    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
}

private fun Context.canShowHomeRoleDialog(): Boolean =
    getSystemService(RoleManager::class.java)?.isRoleAvailable(RoleManager.ROLE_HOME) == true
