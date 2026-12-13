package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind

/**
 * One app the "Open an app" gesture picker may bind: its identity, its name and the profile kind the sealed
 * binding stores (never a serial, and never a Private Space app; gestures spec rules 22-23).
 */
@Immutable
data class GestureAppOption(
    val packageName: String,
    val activityName: String,
    val profileSerial: Long,
    val label: String,
    val profile: BoundAppProfile,
)

/** Everything the user can launch today that a binding may store; Private Space apps are never here. */
internal fun AppIndex.toGestureAppOptions(): List<GestureAppOption> = entries
    .filter { !it.isSuspended && !it.isArchived && it.profileKind != ProfileKind.Private }
    .mapNotNull { entry ->
        val profile = when (entry.profileKind) {
            ProfileKind.Personal -> BoundAppProfile.Personal
            ProfileKind.Work, ProfileKind.Clone -> BoundAppProfile.Work
            ProfileKind.Private -> null
        } ?: return@mapNotNull null
        GestureAppOption(
            packageName = entry.id.packageName,
            activityName = entry.id.activityName,
            profileSerial = entry.id.profileSerial,
            label = entry.label,
            profile = profile,
        )
    }
