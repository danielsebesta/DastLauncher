package dev.sebesta.dastlauncher.feature.search.data

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.tryStartActivity
import javax.inject.Inject

internal class ViewIntentContactOpener @Inject constructor(
    @ApplicationContext private val context: Context,
) : ContactOpener {
    override fun open(lookupUri: String): Boolean =
        context.tryStartActivity(Intent(Intent.ACTION_VIEW, lookupUri.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
