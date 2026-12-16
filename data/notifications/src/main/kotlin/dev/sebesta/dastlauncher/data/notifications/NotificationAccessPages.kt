package dev.sebesta.dastlauncher.data.notifications

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/** The system pages the notification access flow opens (spec §2.1 rules 3 and 4). */
object NotificationAccessPages {
    /**
     * The page where the user allows DastLauncher to read notifications.
     *
     * Android 11 and newer open DastLauncher's own row in that list, so the user does not have to find it; Android 10
     * opens the list itself. The row page reads the component as a flattened string; handed a [ComponentName] it
     * finds no row and closes at once, so the user only sees Settings flash.
     */
    fun access(context: Context): Intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
            .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, component(context).flattenToString())
    } else {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    /** DastLauncher's App info page, where "Allow restricted settings" lives (settings spec rule 22). */
    fun appInfo(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

    /** The listener component the service is declared as, and that [access] opens the row for. */
    fun component(context: Context): ComponentName =
        ComponentName(context, DastNotificationListenerService::class.java)
}
