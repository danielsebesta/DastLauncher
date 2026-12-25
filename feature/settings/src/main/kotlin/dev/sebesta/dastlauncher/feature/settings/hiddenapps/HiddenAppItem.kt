package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.library.AppKey

internal data class HiddenAppItem(
    val id: AppEntryId,
    val label: String,
    val profileKind: ProfileKind,
    val level: HiddenLevel,
) {
    val key: String get() = "${id.packageName}/${id.activityName}/${id.profileSerial}"

    val isWork: Boolean get() = profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone

    fun libraryKey(): AppKey = AppKey(id.packageName, id.activityName, profileKind.storedProfile())
}

internal fun AppEntry.belongsOnHiddenAppsPage(): Boolean =
    hiddenLevel != HiddenLevel.Shown && profileKind != ProfileKind.Private && !isSelf

internal fun List<AppEntry>.hiddenAppItems(): List<HiddenAppItem> = filter { it.belongsOnHiddenAppsPage() }
    .map { HiddenAppItem(id = it.id, label = it.label, profileKind = it.profileKind, level = it.hiddenLevel) }
