package dev.sebesta.dastlauncher.data.search.typed

/**
 * Reads a leading bang (`!yt cats`). The prefix is the whole first token, so `!w` and `!wa` stay distinct.
 * An unknown prefix is not a bang, and the ordinary web chip is left to answer. A known bang with no query is
 * returned with a null address so nothing opens.
 */
object BangParser {
    private val BANG = Regex("^!([A-Za-z0-9]+)\\s*(.*)$")

    fun parse(text: String): BangQuery? {
        val match = BANG.matchEntire(text.trim()) ?: return null
        val bang = BangTable.byPrefix(match.groupValues[PREFIX].lowercase()) ?: return null
        val query = match.groupValues[QUERY].trim()
        val url = if (query.isEmpty()) null else bang.urlFor(query)
        return BangQuery(bang.id, bang.site, query, url)
    }

    /** The site name a privacy note should show, or null when [id] is not a bundled bang. */
    fun siteName(id: String): String? = BangTable.byId(id)?.site

    fun known(id: String): Boolean = BangTable.byId(id) != null

    private const val PREFIX = 1
    private const val QUERY = 2
}
