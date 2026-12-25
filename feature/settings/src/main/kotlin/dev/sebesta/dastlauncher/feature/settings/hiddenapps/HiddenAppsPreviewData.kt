package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind

internal object HiddenAppsPreviewData {
    private const val WORK_SERIAL = 10L

    val apps: List<HiddenAppItem> = listOf(
        item("Banking", HiddenLevel.Never),
        item("Calculator", HiddenLevel.SearchOnly),
        item("Mail", HiddenLevel.SearchOnly, ProfileKind.Work),
        item("Weather", HiddenLevel.Never),
    )

    val filled = HiddenAppsUiState(isLoaded = true, apps = apps)

    val empty = HiddenAppsUiState(isLoaded = true)

    private fun item(label: String, level: HiddenLevel, kind: ProfileKind = ProfileKind.Personal) = HiddenAppItem(
        id = AppEntryId(
            packageName = "com.example.${label.lowercase()}",
            activityName = "Main",
            profileSerial = if (kind == ProfileKind.Work) WORK_SERIAL else 0L,
        ),
        label = label,
        profileKind = kind,
        level = level,
    )
}
