package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingAction

internal object NotificationCallReader {
    fun caller(extras: Bundle?): Person? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) extras?.parcelable(Notification.EXTRA_CALL_PERSON) else null

    fun verification(extras: Bundle?): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) extras.text(Notification.EXTRA_VERIFICATION_TEXT) else ""

    fun actions(extras: Bundle?): List<IncomingAction> {
        if (extras == null || caller(extras) == null) return emptyList()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) callActions(extras) else emptyList()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun callActions(extras: Bundle): List<IncomingAction> = listOf(
        Notification.EXTRA_ANSWER_INTENT to NotificationActionKind.AnswerCall,
        Notification.EXTRA_DECLINE_INTENT to NotificationActionKind.DeclineCall,
        Notification.EXTRA_HANG_UP_INTENT to NotificationActionKind.HangUpCall,
    ).mapNotNull { (key, kind) ->
        extras.parcelable<PendingIntent>(key)?.let { intent ->
            IncomingAction(id = kind.name, label = "", intent = intent, kind = kind, opensApp = intent.opensActivity())
        }
    }
}

internal fun PendingIntent.opensActivity(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && runCatching { isActivity }.getOrDefault(false)
