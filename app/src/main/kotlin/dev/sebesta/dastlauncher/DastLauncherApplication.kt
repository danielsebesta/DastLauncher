package dev.sebesta.dastlauncher

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import javax.inject.Inject

@HiltAndroidApp
class DastLauncherApplication : Application() {
    @Inject
    lateinit var installIdGuard: InstallIdGuard

    override fun onCreate() {
        super.onCreate()
        // First thing after the graph is built: the graph opens no store until a reader asks, and no reader exists
        // before this returns, so the stores are reset before anything reads them (settings rule 68).
        val installState = installIdGuard.check()
        if (installState.transferredDataFound) {
            // The event only. What was discarded is not logged, because none of it may leave the phone.
            Log.i(TAG, "Stored data came from another install and was discarded")
        }
    }

    private companion object {
        const val TAG = "DastLauncher"
    }
}
