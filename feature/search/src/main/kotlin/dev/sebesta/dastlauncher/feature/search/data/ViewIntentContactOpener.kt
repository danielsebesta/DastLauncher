package dev.sebesta.dastlauncher.feature.search.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Opens a contact in whatever app handles contacts, which needs no permission of ours. */
internal class ViewIntentContactOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : ContactOpener {
    override fun open(lookupUri: String): Boolean = try {
        context.startActivity(Intent(Intent.ACTION_VIEW, lookupUri.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
