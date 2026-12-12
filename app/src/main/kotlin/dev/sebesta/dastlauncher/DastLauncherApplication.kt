package dev.sebesta.dastlauncher

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import dev.sebesta.dastlauncher.core.datastore.checkInstallIdOnStartup

@HiltAndroidApp
class DastLauncherApplication : Application() {
    override fun onCreate() {
        // Before super.onCreate: Hilt builds the graph there, and the graph opens the settings store and the
        // database, which must happen only after the install ID has been checked (settings rule 68).
        val installState = checkInstallIdOnStartup(this)
        super.onCreate()
        if (installState.transferredDataFound) {
            // The event only. What was discarded is not logged, because none of it may leave the phone.
            Log.i(TAG, "Stored data came from another install and was discarded")
        }
    }

    private companion object {
        const val TAG = "DastLauncher"
    }
}
