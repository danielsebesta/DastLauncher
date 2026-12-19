package dev.sebesta.dastlauncher.data.icons.resolve

internal object GenericIconMatch {
    fun drawable(
        pack: IconPackCatalog,
        packageName: String,
        className: String,
        category: Int? = null,
    ): String? {
        val suggested = PackGenericIconKeySuggestions.forActivity(packageName, className, category).toSet()
        val keys = PackGenericIconKey.lookupOrder.filter { key -> key in suggested }
        return keys.firstNotNullOfOrNull { key -> drawableForKey(pack, key) }
    }

    private fun drawableForKey(pack: IconPackCatalog, key: PackGenericIconKey): String? =
        pack.items
            .filter { item -> key.matchesComponent(item.component) }
            .firstOrNull { item -> item.drawable in pack.drawableNames }
            ?.drawable
}
