package dev.sebesta.dastlauncher.data.homerole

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

fun Context.openHomeAppSettings() {
    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
}

private fun Context.canShowHomeRoleDialog(): Boolean =
    getSystemService(RoleManager::class.java)?.isRoleAvailable(RoleManager.ROLE_HOME) == true
