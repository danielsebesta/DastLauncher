package dev.sebesta.dastlauncher.data.icons.resolve

internal const val SAMPLE_PACKAGE = "com.example.sample"
internal const val OTHER_PACKAGE = "com.example.other"
internal const val OTHER_PACKAGE_CLASS = "com.example.other.Main"
internal const val SAMPLE_CLASS = "com.example.sample.Main"
internal const val OTHER_CLASS = "com.example.sample.Other"
internal const val UNLISTED_CLASS = "com.example.sample.Unlisted"
internal const val RELATIVE_CLASS = ".Main"
internal const val PACK_HIGH = "com.example.pack.high"
internal const val PACK_LOW = "com.example.pack.low"
internal const val PACK_OTHER = "com.example.pack.other"
internal const val HIGH_ICON = "high_icon"
internal const val LOW_ICON = "low_icon"
internal const val STATIC_ICON = "static_icon"
internal const val GONE_DRAWABLE = "gone_icon"
internal const val DAY_PREFIX = "day_"
internal const val PADDED_DAY = "day_01"
internal const val FIRST_DAY = 1
internal const val SECOND_DAY = 2
internal const val MISSING_DAY = 17
internal const val API_29 = 29
internal const val API_BEFORE_MONOCHROME = IconResolver.MONOCHROME_API - 1

internal fun component(packageName: String, className: String): String = "ComponentInfo{$packageName/$className}"

internal fun iconPack(packageName: String, vararg items: Pair<String, String>): IconPackCatalog {
    val mapped = items.map { (component, drawable) -> IconPackCatalog.Item(component, drawable) }
    return IconPackCatalog(
        packageName = packageName,
        items = mapped,
        drawableNames = mapped.map { item -> item.drawable }.toSet(),
    )
}

internal fun withCalendar(
    catalog: IconPackCatalog,
    component: String,
    prefix: String,
    missingDays: Set<Int> = emptySet(),
): IconPackCatalog {
    val names = calendarNames(prefix, missingDays)
    return catalog.copy(
        calendars = catalog.calendars + IconPackCatalog.Calendar(component, prefix),
        drawableNames = catalog.drawableNames + names,
    )
}

internal fun calendarNames(prefix: String, missingDays: Set<Int> = emptySet()): Set<String> =
    (1..IconResolver.CALENDAR_DAY_COUNT)
        .filterNot { day -> day in missingDays }
        .map { day -> prefix + day }
        .toSet()

internal fun appSeries(prefix: String = DAY_PREFIX, missingDays: Set<Int> = emptySet()): AppCalendarSeries =
    AppCalendarSeries(prefix = prefix, drawableNames = calendarNames(prefix, missingDays))

internal fun resolvePacks(
    vararg packs: IconPackCatalog,
    className: String = SAMPLE_CLASS,
    dayOfMonth: Int = FIRST_DAY,
    appCalendar: AppCalendarSeries? = null,
): ResolvedIcon = IconResolver.resolve(
    IconResolveRequest(
        packageName = SAMPLE_PACKAGE,
        className = className,
        apiLevel = API_29,
        packs = packs.toList(),
        appCalendar = appCalendar,
        dayOfMonth = dayOfMonth,
    ),
)
