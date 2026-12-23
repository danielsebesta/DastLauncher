package dev.sebesta.dastlauncher.data.icons.resolve

internal class IconPackIndex private constructor(
    private val drawables: Map<ParsedComponent, String>,
    private val calendarPrefixes: Map<ParsedComponent, String>,
    private val genericDrawables: Map<PackGenericIconKey, String>,
) {
    fun drawable(packageName: String, className: String): String? =
        drawables[ParsedComponent(packageName, className)]

    fun calendarPrefix(packageName: String, className: String): String? =
        calendarPrefixes[ParsedComponent(packageName, className)]

    fun genericDrawable(key: PackGenericIconKey): String? = genericDrawables[key]

    companion object {
        fun of(catalog: IconPackCatalog): IconPackIndex {
            val drawables = HashMap<ParsedComponent, String>()
            val generic = HashMap<PackGenericIconKey, String>()
            for (item in catalog.items) {
                if (item.drawable !in catalog.drawableNames) continue
                ComponentInfoParser.parse(item.component)?.let { drawables.putIfAbsent(it, item.drawable) }
                genericKeyOf(item.component)?.let { generic.putIfAbsent(it, item.drawable) }
            }
            val calendars = HashMap<ParsedComponent, String>()
            for (calendar in catalog.calendars) {
                ComponentInfoParser.parse(calendar.component)?.let { calendars.putIfAbsent(it, calendar.prefix) }
            }
            return IconPackIndex(drawables, calendars, generic)
        }

        private fun genericKeyOf(component: String): PackGenericIconKey? {
            val token = component.lastIndexOf(':')
            return if (token < 0) null else PackGenericIconKey.fromToken(component.substring(token))
        }
    }
}
