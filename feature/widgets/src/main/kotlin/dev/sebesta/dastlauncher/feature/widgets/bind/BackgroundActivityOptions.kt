package dev.sebesta.dastlauncher.feature.widgets.bind

import android.app.ActivityOptions
import android.os.Build
import android.os.Bundle

internal object BackgroundActivityOptions {
    fun forConfigureLaunch(): Bundle? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return null
        return ActivityOptions.makeBasic()
            .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
            .toBundle()
    }
}
