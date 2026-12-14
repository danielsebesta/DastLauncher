package dev.sebesta.dastlauncher.data.search.typed

/**
 * Bundled bangs. The list is fixed in the app; bang lists are never fetched.
 *
 * | Bang | Site |
 * | !w | Wikipedia |
 * | !yt | YouTube |
 * | !gh | GitHub |
 * | !maps | Google Maps |
 * | !wa | WolframAlpha |
 * | !so | Stack Overflow |
 * | !r | Reddit |
 * | !mdn | MDN |
 * | !osm | OpenStreetMap |
 * | !seznam | Seznam |
 *
 * A bang is something the user typed on purpose, so it still becomes a chip when the chosen engine is "none".
 * The privacy note still has to be accepted once, and the note names the site. A bang with no query opens nothing.
 */
internal object BangTable {
    private val all = listOf(
        bang("w", "Wikipedia", "https://en.wikipedia.org/w/index.php?search=${WebEngine.PLACEHOLDER}"),
        bang("yt", "YouTube", "https://www.youtube.com/results?search_query=${WebEngine.PLACEHOLDER}"),
        bang("gh", "GitHub", "https://github.com/search?q=${WebEngine.PLACEHOLDER}"),
        bang("maps", "Google Maps", "https://www.google.com/maps/search/?api=1&query=${WebEngine.PLACEHOLDER}"),
        bang("wa", "WolframAlpha", "https://www.wolframalpha.com/input?i=${WebEngine.PLACEHOLDER}"),
        bang("so", "Stack Overflow", "https://stackoverflow.com/search?q=${WebEngine.PLACEHOLDER}"),
        bang("r", "Reddit", "https://www.reddit.com/search/?q=${WebEngine.PLACEHOLDER}"),
        bang("mdn", "MDN", "https://developer.mozilla.org/en-US/search?q=${WebEngine.PLACEHOLDER}"),
        bang("osm", "OpenStreetMap", "https://www.openstreetmap.org/search?query=${WebEngine.PLACEHOLDER}"),
        bang("seznam", "Seznam", "https://search.seznam.cz/?q=${WebEngine.PLACEHOLDER}"),
    )

    private val byPrefix = all.associateBy { it.prefix }
    private val byId = all.associateBy { it.id }

    fun byPrefix(prefix: String): BundledBang? = byPrefix[prefix]

    fun byId(id: String): BundledBang? = byId[id]

    private fun bang(prefix: String, site: String, address: String) = BundledBang(prefix, site, address)
}

internal data class BundledBang(val prefix: String, val site: String, val address: String) {
    val id: String get() = "bang:$prefix"

    fun urlFor(query: String): String = WebEngine(id, site, address).urlFor(query).orEmpty()
}
