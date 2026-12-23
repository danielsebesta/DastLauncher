package dev.sebesta.dastlauncher.data.icons.resolve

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
)
