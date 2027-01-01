package dev.sebesta.dastlauncher.core.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings

fun Context.tryStartActivity(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}

fun Context.startActivityOrSettings(intent: Intent) {
    if (!tryStartActivity(intent)) tryStartActivity(Intent(Settings.ACTION_SETTINGS))
}
