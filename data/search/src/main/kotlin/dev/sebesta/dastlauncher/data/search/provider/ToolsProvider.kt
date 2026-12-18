package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.tools.NumberTools
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneConverter
import dev.sebesta.dastlauncher.data.search.typed.TypedValueDetector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * The calculator, or when the text is not a calculation the unit converter, or else a time-zone question.
 * A phone number is never any of them. [calculatorOn] is the field menu's calculator option; off leaves the
 * converter and the time zones alone. [tools] gives the calculator and the converter for the current language.
 * The engine calls providers off the main thread, so the parsing here never holds up a frame.
 */
internal class ToolsProvider(
    private val tools: () -> NumberTools,
    private val calculatorOn: StateFlow<Boolean> = MutableStateFlow(true),
    private val timeZones: TimeZoneConverter = TimeZoneConverter(),
) : SearchProvider {
    override val source = SearchSource.Tools

    override fun search(query: SearchQuery): Flow<List<SearchResult>> {
        val text = query.text
        if (TypedValueDetector.isPhoneNumber(text)) return flowOf(emptyList())
        val numbers = tools()
        val calculation = if (calculatorOn.value) numbers.calculator.evaluate(text) else null
        val result: ToolResult? = calculation?.let { ToolResult.Calculation(it) }
            ?: numbers.converter.convert(text)?.let { ToolResult.Conversion(it) }
            ?: timeZones.convert(text)?.let { ToolResult.TimeZone(it) }
        return flowOf(listOfNotNull(result))
    }
}
