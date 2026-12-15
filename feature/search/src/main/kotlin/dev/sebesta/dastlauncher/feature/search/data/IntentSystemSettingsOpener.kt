package dev.sebesta.dastlauncher.feature.search.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.search.settings.SystemSettingsEntries
import javax.inject.Inject

/**
 * Starts a device settings screen with the public `Settings.ACTION_*` intent the entry stands for. The start is
 * guarded: a device that does not answer the page any more, or forbids it, leaves search open with its snackbar.
 */
internal class IntentSystemSettingsOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : SystemSettingsOpener {
    override fun open(id: String): Boolean {
        val intent = SystemSettingsEntries.intentFor(id) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
