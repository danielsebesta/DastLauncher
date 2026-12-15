package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * [AlarmManager.setAndAllowWhileIdle]: an inexact alarm that needs no permission. The system may deliver it some
 * minutes late, which is right for a digest, and it still fires while the device dozes.
 */
internal class AndroidSummaryAlarms @Inject constructor(
    @ApplicationContext private val context: Context,
) : SummaryAlarms {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun setAt(triggerAtMillis: Long) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent())
    }

    override fun cancel() {
        val pending = pendingIntent()
        alarmManager.cancel(pending)
        pending.cancel()
    }

    // The same intent every time, so the system treats each call as the one alarm and replaces it.
    private fun pendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(SummaryDigestIntents.ACTION_FIRE).setPackage(context.packageName),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private companion object {
        const val REQUEST_CODE = 1
    }
}
