package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow

/** An app index a test controls, in the shape the picker reads it. */
internal class FakeAppIndexRepository(initial: AppIndex = readyIndex()) : AppIndexRepository {
    val current = MutableStateFlow(initial)

    override val index: StateFlow<AppIndex> = current
    override val packageChanges: Flow<PackageChange> = emptyFlow()

    override fun refresh() = Unit

    override fun recheckPackage(packageName: String, profileSerial: Long) = Unit

    override fun markLaunched(id: AppEntryId) = Unit

    override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult =
        ProfilePauseResult.Requested
}

internal fun entry(
    packageName: String,
    label: String,
    serial: Long = PERSONAL_SERIAL,
    kind: ProfileKind = ProfileKind.Personal,
    isSuspended: Boolean = false,
) = AppEntry(
    id = AppEntryId(packageName = packageName, activityName = "$packageName.Main", profileSerial = serial),
    label = label,
    profileKind = kind,
    section = label.take(1).uppercase(),
    isSuspended = isSuspended,
)

/** Every entry in one section, so a test does not have to spell the sections out. */
internal fun readyIndex(vararg entries: AppEntry, profiles: List<AppProfile> = personalProfile()): AppIndex = AppIndex(
    status = AppIndexStatus.Ready,
    sections = if (entries.isEmpty()) emptyList() else listOf(AppSection(label = "A", entries = entries.toList())),
    profiles = profiles,
    canPauseProfiles = true,
    privateSpace = null,
)

internal fun personalProfile() = listOf(
    AppProfile(serial = PERSONAL_SERIAL, kind = ProfileKind.Personal, isPaused = false),
)

internal const val PERSONAL_SERIAL = 0L
