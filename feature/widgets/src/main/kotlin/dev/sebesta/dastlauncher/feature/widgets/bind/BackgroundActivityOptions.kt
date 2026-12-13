package dev.sebesta.dastlauncher.feature.widgets.bind

import android.app.ActivityOptions
import android.os.Build
import android.os.Bundle

internal object BackgroundActivityOptions {
    /** Lets the provider's configure screen open from another app or profile on Android 14 and later (rule 12). */
    fun forConfigureLaunch(): Bundle? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return null
        return ActivityOptions.makeBasic()
            .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
            .toBundle()
    }
}
