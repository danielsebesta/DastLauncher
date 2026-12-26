package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

private const val SHORTCUT_ACTIVITY_PREFIX = "shortcut:"

internal fun ShortcutKey.iconChoiceId(profiles: List<AppProfile>): AppEntryId? {
    if (profile == StoredProfileKind.Private) return null
    val serial = profiles.firstOrNull { it.kind.storedProfile() == profile }?.serial ?: return null
    return AppEntryId(packageName, "$SHORTCUT_ACTIVITY_PREFIX$shortcutId", serial)
}
