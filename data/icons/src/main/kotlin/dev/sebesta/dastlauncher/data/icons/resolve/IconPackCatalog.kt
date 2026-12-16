package dev.sebesta.dastlauncher.data.icons.resolve

/**
 * One icon pack's mappings, already read by the caller.
 *
 * [items] and [calendars] keep the pack's component strings. [drawableNames] lists drawable
 * resources that exist, with no file extension. A specific icon whose name is missing from that
 * set is skipped. Background, mask and overlay layers are not stored: version 1.0 does not draw
 * them. A pack that is not [installed] or not [readable] contributes nothing. A [themed] pack is
 * skipped while the themed-icons switch is off.
 *
 * In a priority list the first catalog is tried first.
 */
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
    /** An item from the pack file: a component string and a drawable resource name. */
    data class Item(
        val component: String,
        val drawable: String,
    )

    /** A calendar element: a component string and the drawable-name prefix. */
    data class Calendar(
        val component: String,
        val prefix: String,
    )
}
