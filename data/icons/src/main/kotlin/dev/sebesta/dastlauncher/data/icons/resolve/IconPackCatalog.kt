package dev.sebesta.dastlauncher.data.icons.resolve

internal data class IconPackCatalog(
    val packageName: String,
    val items: List<Item> = emptyList(),
    val calendars: List<Calendar> = emptyList(),
    val drawableNames: Set<String> = emptySet(),
    val installed: Boolean = true,
    val readable: Boolean = true,
    val themed: Boolean = false,
    val stamp: String = "",
) {
    val index: IconPackIndex by lazy { IconPackIndex.of(this) }

    data class Item(
        val component: String,
        val drawable: String,
    )

    data class Calendar(
        val component: String,
        val prefix: String,
    )
}
