package dev.sebesta.dastlauncher.data.apps

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.UserHandle
import android.os.UserManager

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

/**
 * The broadcasts that say a profile is no longer there for the launcher: a work profile paused, the private space
 * locked, or a profile that stopped. Each one names its profile in the `EXTRA_USER` extra.
 */
internal fun unavailableProfileActions(): List<String> = buildList {
    add(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        add(Intent.ACTION_PROFILE_INACCESSIBLE)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        add(Intent.ACTION_PROFILE_UNAVAILABLE)
    }
}

/** The event one of these broadcasts stands for. */
internal fun platformEventOf(intent: Intent, userManager: UserManager): PlatformEvent {
    val action = intent.action
    return when {
        action == Intent.ACTION_LOCALE_CHANGED -> PlatformEvent.LocaleChanged
        action in unavailableProfileActions() -> PlatformEvent.ProfileUnavailable(profileSerialOf(intent, userManager))
        else -> PlatformEvent.ProfilesChanged
    }
}

/** The profile a broadcast names in its `EXTRA_USER` extra, or null when it names one this app cannot resolve. */
private fun profileSerialOf(intent: Intent, userManager: UserManager): Long? {
    val named = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        intent.getParcelableExtra(Intent.EXTRA_USER, UserHandle::class.java)
    } else {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra(Intent.EXTRA_USER) as? UserHandle
    }
    return named?.let { runCatching { userManager.getSerialNumberForUser(it) }.getOrNull() }?.takeIf { it >= 0 }
}
