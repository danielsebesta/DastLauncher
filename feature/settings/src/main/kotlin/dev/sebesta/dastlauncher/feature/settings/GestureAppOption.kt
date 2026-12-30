package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind

@Immutable
data class GestureAppOption(
    val packageName: String,
    val activityName: String,
    val profileSerial: Long,
    val label: String,
    val profile: BoundAppProfile,
)

internal fun List<GestureAppOption>.optionFor(target: GestureAction.OpenApp): GestureAppOption? =
    firstOrNull { option ->
        option.packageName == target.packageName &&
            option.activityName == target.activityName &&
            option.profile == target.profile
    }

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
