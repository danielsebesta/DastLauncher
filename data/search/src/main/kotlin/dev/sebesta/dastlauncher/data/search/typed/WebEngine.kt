package dev.sebesta.dastlauncher.data.search.typed

import java.net.URLEncoder

/**
 * A web search engine (rule 58 and 59). [address] holds [PLACEHOLDER] exactly once; it is null for the system's own
 * web-search action, which takes the text itself.
 */
data class WebEngine(val id: String, val name: String, val address: String?) {
    /** The address to open for [text], percent-encoded, or null for the system web search. */
    fun urlFor(text: String): String? {
        val template = address ?: return null
        return template.replace(PLACEHOLDER, URLEncoder.encode(text, Charsets.UTF_8.name()).replace("+", "%20"))
    }

    companion object {
        const val PLACEHOLDER = "{query}"

        /** Whether [address] is a valid custom engine: http or https, with the placeholder exactly once. */
        fun isValidAddress(address: String): Boolean =
            (address.startsWith("http://") || address.startsWith("https://")) &&
                address.split(PLACEHOLDER).size == 2

        /** Rule 59: the engine used until the user picks another. */
        val Default: WebEngine get() = Defaults.first()

        /** No web engine is selected. Local typed-value actions are unaffected. */
        val None = WebEngine("none", "None", null)

        fun byId(id: String?): WebEngine? = Defaults.firstOrNull { it.id == id }

        val Defaults = listOf(
            WebEngine("duckduckgo", "DuckDuckGo", "https://duckduckgo.com/?q=$PLACEHOLDER"),
            WebEngine("startpage", "Startpage", "https://www.startpage.com/do/search?query=$PLACEHOLDER"),
            WebEngine("brave", "Brave Search", "https://search.brave.com/search?q=$PLACEHOLDER"),
            WebEngine("ecosia", "Ecosia", "https://www.ecosia.org/search?q=$PLACEHOLDER"),
            WebEngine("google", "Google", "https://www.google.com/search?q=$PLACEHOLDER"),
            WebEngine("bing", "Bing", "https://www.bing.com/search?q=$PLACEHOLDER"),
            WebEngine("seznam", "Seznam", "https://search.seznam.cz/?q=$PLACEHOLDER"),
            WebEngine("system", "System web search", null),
            None,
        )
    }
}
