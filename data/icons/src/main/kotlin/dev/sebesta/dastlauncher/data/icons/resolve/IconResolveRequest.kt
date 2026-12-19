package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback

internal data class IconResolveRequest(
    val packageName: String,
    val className: String,
    val choice: PerAppIconChoice = PerAppIconChoice.Automatic,
    val themedIcons: Boolean = false,
    val apiLevel: Int,
    val platformHasMonochrome: Boolean = false,
    val packs: List<IconPackCatalog> = emptyList(),
    val appCalendar: AppCalendarSeries? = null,
    val dayOfMonth: Int,
    val applicationCategory: Int? = null,
    val materialSymbolsDefault: Boolean = false,
    val intentSymbol: String? = null,
    val unknownAppIconFallback: UnknownAppIconFallback = UnknownAppIconFallback.Default,
    val unknownAppMonogram: String = "?",
)
