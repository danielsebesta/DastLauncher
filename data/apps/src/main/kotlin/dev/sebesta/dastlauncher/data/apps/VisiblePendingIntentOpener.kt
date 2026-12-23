package dev.sebesta.dastlauncher.data.apps

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class VisiblePendingIntentOpener @Inject constructor(
    @ApplicationContext private val context: Context,
    private val origin: LaunchOrigin,
) : PendingIntentOpener {
    override fun open(intent: PendingIntent, sourceBounds: SourceBounds?): Boolean {
        val options = (origin.startOf(null, sourceBounds).options ?: ActivityOptions.makeBasic()).allowingTheStart()
        return try {
            intent.send(context, 0, null, null, null, null, options.toBundle())
            origin.onLaunched(null)
            true
        } catch (_: PendingIntent.CanceledException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun ActivityOptions.allowingTheStart(): ActivityOptions = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA -> setPendingIntentBackgroundActivityStartMode(
            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_IF_VISIBLE,
        )

        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> setPendingIntentBackgroundActivityStartMode(
            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED,
        )

        else -> this
    }
}
