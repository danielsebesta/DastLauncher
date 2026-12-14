package dev.sebesta.dastlauncher.data.search.typed

/**
 * A local bang the user typed. [url] is null when there is no query after the bang: that opens nothing.
 *
 * [query] is the text after the bang, which is what the site's address receives. The privacy note still runs the
 * first time, and it names [site].
 */
data class BangQuery(val id: String, val site: String, val query: String, val url: String?)
