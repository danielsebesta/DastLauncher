package dev.sebesta.dastlauncher.feature.settings

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Reads the lock service's state from the system on every ask; nothing about it is stored. */
@Singleton
internal class AndroidLockServiceStatus @Inject constructor(
    @ApplicationContext private val context: Context,
) : LockServiceStatus {
    override fun isEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        val target = ComponentName(context, LOCK_SERVICE_CLASS_NAME)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == target }
    }
}
