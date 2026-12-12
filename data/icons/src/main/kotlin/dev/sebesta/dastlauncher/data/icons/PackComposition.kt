package dev.sebesta.dastlauncher.data.icons

/**
 * The fallback layers some packs write in their `appfilter` beside the items: a background plate, a mask for that
 * plate, an overlay drawn over the plate, and the scale the overlay is drawn at. Used only when the drawable an item
 * names cannot be loaded; a drawable that loads is drawn exactly as the pack drew it.
 */
internal data class PackComposition(
    val back: List<String> = emptyList(),
    val mask: String? = null,
    val upon: String? = null,
    val scale: Float? = null,
) {
    val isDefined: Boolean get() = back.isNotEmpty() || mask != null || upon != null || scale != null
}
