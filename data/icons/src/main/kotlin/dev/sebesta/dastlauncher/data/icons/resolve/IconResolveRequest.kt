package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback

/**
 * Everything needed to choose an icon, with no Android resources attached.
 *
 * [dayOfMonth] is the Gregorian day in the device's current time zone, from 1 to
 * [IconResolver.CALENDAR_DAY_COUNT]. The caller passes a new day when the date or zone changes,
 * so a calendar icon updates without this module reading a clock.
 *
 * [platformHasMonochrome] reports the platform icon's own monochrome layer. When it is false, a
 * themed-icons switch does not invent a glyph.
 */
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
    val unknownAppIconFallback: UnknownAppIconFallback = UnknownAppIconFallback.Monogram,
    /** Label-derived monogram when [unknownAppIconFallback] is [UnknownAppIconFallback.Monogram]. */
    val unknownAppMonogram: String = "?",
)
