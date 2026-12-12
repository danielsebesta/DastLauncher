package dev.sebesta.dastlauncher.data.icons.resolve

/**
 * Matches one activity to a pack item.
 *
 * The match is the package and the activity. An activity the pack does not list stays unmatched,
 * even when every listed activity of that package shares one drawable.
 */
internal object StaticIconMatch {
    fun drawable(pack: IconPackCatalog, packageName: String, className: String): String? {
        val matches = mappings(pack).filter { mapping -> mapping.matches(packageName, className) }
        return matches.firstOrNull { mapping -> mapping.drawable in pack.drawableNames }?.drawable
    }

    private fun mappings(pack: IconPackCatalog): List<Mapping> =
        pack.items.mapNotNull { item ->
            ComponentInfoParser.parse(item.component)?.let { parsed -> Mapping(parsed, item.drawable) }
        }

    private data class Mapping(
        val component: ParsedComponent,
        val drawable: String,
    ) {
        fun matches(packageName: String, className: String): Boolean =
            component.packageName == packageName && component.className == className
    }
}
