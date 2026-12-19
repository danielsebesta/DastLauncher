package dev.sebesta.dastlauncher.data.icons

internal data class PackComposition(
    val back: List<String> = emptyList(),
    val mask: String? = null,
    val upon: String? = null,
    val scale: Float? = null,
) {
    val isDefined: Boolean get() = back.isNotEmpty() || mask != null || upon != null || scale != null
}
