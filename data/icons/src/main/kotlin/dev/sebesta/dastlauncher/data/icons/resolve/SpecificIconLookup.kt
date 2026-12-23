package dev.sebesta.dastlauncher.data.icons.resolve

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
        val prefix = pack.index.calendarPrefix(request.packageName, request.className)
        val dayName = prefix?.let { CalendarSeries.drawableName(it, request.dayOfMonth, pack.drawableNames) }
        val drawableName = dayName
            ?: pack.index.drawable(request.packageName, request.className)
            ?: GenericIconMatch.drawable(pack, request.packageName, request.className, request.applicationCategory)
        return drawableName?.let { ResolvedIcon.PackDrawable(pack.packageName, it, themed = pack.themed) }
    }
}

private fun IconPackCatalog.counts(request: IconResolveRequest): Boolean = !themed || request.themedIcons
