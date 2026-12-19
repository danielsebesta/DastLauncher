package dev.sebesta.dastlauncher.data.search.typed

object BangParser {
    private val BANG = Regex("^!([A-Za-z0-9]+)\\s*(.*)$")

    fun parse(text: String): BangQuery? {
        val match = BANG.matchEntire(text.trim()) ?: return null
        val bang = BangTable.byPrefix(match.groupValues[PREFIX].lowercase()) ?: return null
        val query = match.groupValues[QUERY].trim()
        val url = if (query.isEmpty()) null else bang.urlFor(query)
        return BangQuery(bang.id, bang.site, query, url)
    }

    fun siteName(id: String): String? = BangTable.byId(id)?.site

    fun known(id: String): Boolean = BangTable.byId(id) != null

    private const val PREFIX = 1
    private const val QUERY = 2
}
