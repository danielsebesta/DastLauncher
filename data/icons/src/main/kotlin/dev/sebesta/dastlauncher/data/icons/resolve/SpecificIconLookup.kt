package dev.sebesta.dastlauncher.data.icons.resolve

/**
 * Specific icons are tried across every usable pack before the app's own calendar series.
 *
 * Today's calendar drawable replaces the static item when that day exists. A missing day uses
 * the static item. A themed pack is absent from the list while the themed-icons switch is off.
 */
internal object SpecificIconLookup {
    fun find(request: IconResolveRequest): ResolvedIcon? {
        val packs = request.packs.filter { pack -> pack.installed && pack.readable && pack.counts(request) }
        return packs.firstNotNullOfOrNull { pack -> fromPack(pack, request) } ?: appCalendar(request)
    }

    private fun appCalendar(request: IconResolveRequest): ResolvedIcon? {
        val series = request.appCalendar
        val name = series?.let { CalendarSeries.drawableName(it.prefix, request.dayOfMonth, it.drawableNames) }
        return if (series == null || name == null) {
            null
        } else {
            ResolvedIcon.AppCalendarDrawable(packageName = request.packageName, drawableName = name)
        }
    }

    private fun fromPack(pack: IconPackCatalog, request: IconResolveRequest): ResolvedIcon? {
        val prefix = calendarPrefix(pack, request)
        val dayName = prefix?.let { CalendarSeries.drawableName(it, request.dayOfMonth, pack.drawableNames) }
        val drawableName = dayName
            ?: StaticIconMatch.drawable(pack, request.packageName, request.className)
            ?: GenericIconMatch.drawable(pack, request.packageName, request.className, request.applicationCategory)
        return drawableName?.let { ResolvedIcon.PackDrawable(pack.packageName, it, themed = pack.themed) }
    }

    private fun calendarPrefix(pack: IconPackCatalog, request: IconResolveRequest): String? =
        pack.calendars.firstOrNull { calendar ->
            val parsed = ComponentInfoParser.parse(calendar.component)
            parsed?.packageName == request.packageName && parsed.className == request.className
        }?.prefix
}

private fun IconPackCatalog.counts(request: IconResolveRequest): Boolean = !themed || request.themedIcons
