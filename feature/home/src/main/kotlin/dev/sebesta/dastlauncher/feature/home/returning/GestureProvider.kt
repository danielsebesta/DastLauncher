package dev.sebesta.dastlauncher.feature.home.returning

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.res.Resources

internal class GestureProvider(private val activity: Activity) {
    private val packageName: String? by lazy { activity.resources.recentsPackage() }

    fun sent(intent: Intent): Boolean = try {
        val claimsReferrer = listOf(intent, activity.intent).any {
            it.hasExtra(Intent.EXTRA_REFERRER) || it.hasExtra(Intent.EXTRA_REFERRER_NAME)
        }
        !claimsReferrer && packageName != null && activity.referrer?.host == packageName
    } catch (_: RuntimeException) {
        false
    }
}

@SuppressLint("DiscouragedApi")
internal fun Resources.recentsPackage(): String? {
    val id = getIdentifier("config_recentsComponentName", "string", "android")
    return if (id == 0) null else ComponentName.unflattenFromString(getString(id))?.packageName
}
