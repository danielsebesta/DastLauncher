package dev.sebesta.dastlauncher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import kotlin.system.exitProcess

internal class LauncherRestart(
    private val context: Context,
    private val endProcess: () -> Unit = { exitProcess(0) },
) {
    fun restart() {
        context.startActivity(Intent.makeRestartActivityTask(ComponentName(context, HomeActivity::class.java)))
        endProcess()
    }
}
