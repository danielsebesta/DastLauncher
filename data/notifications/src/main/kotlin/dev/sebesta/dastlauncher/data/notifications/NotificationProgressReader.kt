package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import javax.inject.Inject

internal class NotificationProgressReader @Inject constructor(@ApplicationContext private val context: Context) {
    fun read(notification: Notification): ProgressReport? = runCatching {
        val styled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) styledProgress(notification) else null
        styled ?: plainProgress(notification.extras)
    }.getOrNull()

    fun shortStatus(notification: Notification): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) notification.shortCriticalText.orEmpty() else ""

    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    private fun styledProgress(notification: Notification): ProgressReport? {
        val template = notification.extras.getString(Notification.EXTRA_TEMPLATE)
        if (template != Notification.ProgressStyle::class.java.name) return null
        val style = Notification.Builder.recoverBuilder(context, notification).style as? Notification.ProgressStyle
            ?: return null
        return ProgressReport(
            current = style.progress.coerceIn(0, style.progressMax.coerceAtLeast(0)),
            max = style.progressMax,
            indeterminate = style.isProgressIndeterminate,
            progressStyle = true,
            segments = style.progressSegments.map { it.length }.filter { it > 0 },
            points = style.progressPoints.map { it.position }.filter { it in 0..style.progressMax },
        )
    }

    private fun plainProgress(extras: Bundle): ProgressReport? {
        val current = extras.getInt(Notification.EXTRA_PROGRESS, ABSENT)
        val max = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val indeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        val absent = current == ABSENT && max == 0 && !indeterminate
        return if (absent) null else ProgressReport(current.coerceAtLeast(0), max, indeterminate)
    }

    private companion object {
        const val ABSENT = -1
    }
}
