package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.feature.glance.R
import javax.inject.Inject

/**
 * The summary as one quiet notification: a low-importance channel with no sound or vibration, and text made of two
 * numbers. Nothing of the notifications it counts, not even an app's name, goes into it.
 */
internal class AndroidSummaryNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) : SummaryNotifier {
    override fun post(counts: DigestCounts) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        ensureChannel()
        val resources = context.resources
        val text = resources.getQuantityString(
            R.plurals.glance_summary_apps,
            counts.apps,
            resources.getQuantityString(
                R.plurals.glance_summary_notifications,
                counts.notifications,
                counts.notifications,
            ),
            counts.apps,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.glance_ic_summary)
            .setContentTitle(context.getString(R.string.glance_summary_title))
            .setContentText(text)
            .setContentIntent(openSummaryIntent())
            .setAutoCancel(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        @Suppress("MissingPermission") // areNotificationsEnabled() above is false without the grant.
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.glance_summary_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.glance_summary_channel_description)
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    // Home is addressed by its component, not by the HOME category, so opening the summary is not a Home press.
    private fun openSummaryIntent(): PendingIntent {
        val home = context.packageManager.resolveActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(context.packageName),
            0,
        )?.activityInfo
        val intent = Intent(SummaryDigestIntents.ACTION_OPEN).apply {
            if (home !=
                null
            ) {
                component = ComponentName(home.packageName, home.name)
            } else {
                setPackage(context.packageName)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    internal companion object {
        const val CHANNEL_ID = "notification_summary"
        const val NOTIFICATION_ID = 1
        private const val REQUEST_CODE = 2
    }
}
