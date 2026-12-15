package dev.sebesta.dastlauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The scheduled summary's alarm. It counts what is waiting, posts the one notification when that is anything, and arms
 * the next time, all in [SummaryDigest]; this class only keeps the broadcast open while that runs.
 */
@AndroidEntryPoint
class SummaryDigestReceiver : BroadcastReceiver() {
    @Inject
    internal lateinit var digest: SummaryDigest

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                digest.fire()
            } finally {
                pending.finish()
            }
        }
    }
}
