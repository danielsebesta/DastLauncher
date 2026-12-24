package dev.sebesta.dastlauncher.feature.home.returning

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.UserManager

internal class ClosingAppReader(activity: Activity) {
    private val gestures = GestureProvider(activity)
    private val users = activity.getSystemService(Context.USER_SERVICE) as UserManager

    fun closingApp(intent: Intent): ClosingApp? = GestureNavContract.readFrom(intent)
        ?.takeIf { gestures.sent(intent) }
        ?.let { ClosingApp(it.component.packageName, it.component.className, users.getSerialNumberForUser(it.user)) }
}
