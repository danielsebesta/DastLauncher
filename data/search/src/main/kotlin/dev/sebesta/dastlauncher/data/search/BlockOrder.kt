package dev.sebesta.dastlauncher.data.search

class BlockOrder private constructor(private val toolsLead: Boolean) {
    fun positionOf(source: SearchSource): Int =
        if (toolsLead && source == SearchSource.Tools) LEADING else source.ordinal

    companion object {
        private const val LEADING = -1

        fun of(tools: List<SearchResult>): BlockOrder =
            BlockOrder(toolsLead = (tools.firstOrNull() as? ToolResult)?.leads == true)

        fun of(response: SearchResponse?): BlockOrder =
            of(response?.blocks?.firstOrNull { it.source == SearchSource.Tools }?.results.orEmpty())
    }
}
