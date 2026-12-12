package dev.sebesta.dastlauncher.feature.search.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.feature.search.model.StoreApp
import javax.inject.Inject

/**
 * Searches the installed app store through `market://search`, so the app needs no permission and no network. The store
 * is named only when exactly one app handles the address; with several, the system's chooser names them.
 */
internal class MarketStoreSearch @Inject constructor(
    @ApplicationContext private val context: Context,
) : StoreSearch {
    override fun find(): StoreApp? {
        val handlers = handlersOf(marketSearchIntent(""))
        if (handlers.isEmpty()) return null
        val apps = handlers.distinctBy { it.activityInfo.packageName }
        return StoreApp(apps.singleOrNull()?.loadLabel(context.packageManager)?.toString())
    }

    override fun open(query: String): Boolean = try {
        context.startActivity(marketSearchIntent(query).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }

    private fun handlersOf(intent: Intent): List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
}
