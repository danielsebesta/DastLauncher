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
        return keys.firstNotNullOfOrNull { key -> pack.index.genericDrawable(key) }
    }
}
