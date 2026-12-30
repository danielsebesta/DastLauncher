package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerCatalog
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem

internal object IconCoveragePreviewData {
    private const val WORK_SERIAL = 10L
    private const val PACK = "org.example.basic"

    val apps: List<UncoveredApp> = listOf(
        app("Banking"),
        app("Mail", ProfileKind.Work),
        app("Transit tickets"),
        app("Weather"),
    )

    val filled = IconCoverageUiState(isLoaded = true, hasUsablePack = true, apps = apps)

    val complete = IconCoverageUiState(isLoaded = true, hasUsablePack = true)

    val withoutPack = IconCoverageUiState(isLoaded = true)

    val picker = IconReplacementPickerState(
        app = apps.first(),
        isLoaded = true,
        sections = listOf(
            IconReplacementSection("suggested", packLabel = null, icons = listOf(icon("bank"))),
            IconReplacementSection(
                PACK,
                packLabel = "Outline",
                icons = listOf("bank", "calendar", "clock", "mail_outline", "maps", "music", "notes").map(::icon),
            ),
        ),
    )

    fun icon(drawableName: String): IconPickerItem.PackDrawable =
        IconPickerCatalog.packDrawables(PACK, themed = false, drawableNames = listOf(drawableName)).single()

    private fun app(label: String, kind: ProfileKind = ProfileKind.Personal) = UncoveredApp(
        id = AppEntryId(
            packageName = "com.example.${label.lowercase().replace(' ', '.')}",
            activityName = "Main",
            profileSerial = if (kind == ProfileKind.Work) WORK_SERIAL else 0L,
        ),
        label = label,
        profileKind = kind,
    )
}
