package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.tools.Calculator
import dev.sebesta.dastlauncher.data.search.tools.UnitConverter
import dev.sebesta.dastlauncher.data.search.typed.TypedValueDetector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** The calculator, or when the text is not a calculation the unit converter. A phone number is never either. */
internal class ToolsProvider(
    private val calculator: Calculator,
    private val converter: UnitConverter,
) : SearchProvider {
    override val source = SearchSource.Tools

    override fun search(query: SearchQuery): Flow<List<SearchResult>> {
        val text = query.text
        val result: ToolResult? = if (TypedValueDetector.isPhoneNumber(text)) {
            null
        } else {
            calculator.evaluate(text)?.let { ToolResult.Calculation(it) }
                ?: converter.convert(text)?.let { ToolResult.Conversion(it) }
        }
        return flowOf(listOfNotNull(result))
    }
}
