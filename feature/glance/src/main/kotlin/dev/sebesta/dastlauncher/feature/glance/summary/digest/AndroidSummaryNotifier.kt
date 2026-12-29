package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.notifications.QuietSummaryDelivery
import dev.sebesta.dastlauncher.feature.glance.R
import javax.inject.Inject

internal class AndroidSummaryNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) : SummaryNotifier {
    override fun post(counts: DigestCounts) {
        send(counts, null)
    }

    fun clearQuiet() {
        NotificationManagerCompat.from(context).cancel(QUIET_TAG, NOTIFICATION_ID)
    }

    fun send(counts: DigestCounts, receipt: Long?): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!context.summaryChannelAvailable()) return false
        if (receipt == 0L && manager.activeNotifications.none { it.tag == QUIET_TAG && it.id == NOTIFICATION_ID }) {
            return false
        }
        ensureChannel()
        if (manager.getNotificationChannel(CHANNEL_ID) == null) return false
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
            .apply {
                if (receipt != null) addExtras(Bundle().apply { putLong(QuietSummaryDelivery.RECEIPT, receipt) })
            }
            .setSmallIcon(R.drawable.glance_ic_summary)
            .setContentTitle(context.getString(R.string.glance_summary_title))
            .setContentText(text)
            .setContentIntent(openSummaryIntent(quiet = receipt != null))
            .setAutoCancel(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        @Suppress("MissingPermission")
        manager.notify(if (receipt == null) null else QUIET_TAG, NOTIFICATION_ID, notification)
        return true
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

    private fun openSummaryIntent(quiet: Boolean): PendingIntent {
        val home = context.packageManager.resolveActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(context.packageName),
            0,
        )?.activityInfo
        val action = if (quiet) SummaryDigestIntents.ACTION_OPEN_QUIET else SummaryDigestIntents.ACTION_OPEN
        val intent = Intent(action).apply {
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
        private const val QUIET_TAG = "quiet_summary"
        const val CHANNEL_ID = "notification_summary"
        const val NOTIFICATION_ID = 1
        private const val REQUEST_CODE = 2
    }
}
