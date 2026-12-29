package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementTarget

internal data class UncoveredApp(
    val id: AppEntryId,
    val label: String,
    val profileKind: ProfileKind,
    val systemLabel: String = label,
) {
    val key: String get() = "${id.packageName}/${id.activityName}/${id.profileSerial}"

    val isWork: Boolean get() = profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone

    fun replacementTarget() = IconReplacementTarget(id, label, systemLabel)
}

internal fun AppEntry.canMissAPackIcon(): Boolean =
    hiddenLevel == HiddenLevel.Shown && profileKind != ProfileKind.Private && !isSelf && !isProfilePaused && !isArchived

internal fun List<AppEntry>.packIconCandidates(): List<UncoveredApp> = filter { it.canMissAPackIcon() }
    .distinctBy { it.id }
    .map { UncoveredApp(id = it.id, label = it.label, profileKind = it.profileKind, systemLabel = it.systemLabel) }
