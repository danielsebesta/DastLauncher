package dev.sebesta.dastlauncher.data.apps

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build

/** The protected system broadcasts that tell of a profile coming, going, pausing, locking or a language change. */
internal fun Context.registerSystemBroadcasts(receiver: BroadcastReceiver) {
    val filter = IntentFilter().apply { systemActions().forEach(::addAction) }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        // Only the system sends these protected broadcasts, and it reaches non-exported receivers too.
        registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
        registerReceiver(receiver, filter)
    }
}

private fun systemActions(): List<String> = buildList {
    add(Intent.ACTION_LOCALE_CHANGED)
    add(Intent.ACTION_MANAGED_PROFILE_ADDED)
    add(Intent.ACTION_MANAGED_PROFILE_REMOVED)
    add(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
    add(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
    add(Intent.ACTION_MANAGED_PROFILE_UNLOCKED)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        add(Intent.ACTION_PROFILE_ADDED)
        add(Intent.ACTION_PROFILE_REMOVED)
        add(Intent.ACTION_PROFILE_ACCESSIBLE)
        add(Intent.ACTION_PROFILE_INACCESSIBLE)
    }
    // Protected only from Android 15; below that anyone could send them.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        add(Intent.ACTION_PROFILE_AVAILABLE)
        add(Intent.ACTION_PROFILE_UNAVAILABLE)
    }
}
