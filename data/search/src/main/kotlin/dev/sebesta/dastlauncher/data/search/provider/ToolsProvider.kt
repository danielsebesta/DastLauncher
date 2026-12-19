package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.tools.DateOffsetTool
import dev.sebesta.dastlauncher.data.search.tools.DatedTimeZoneConverter
import dev.sebesta.dastlauncher.data.search.tools.NumberTools
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneConverter
import dev.sebesta.dastlauncher.data.search.typed.TypedValueDetector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

internal class ToolsProvider(
    private val tools: () -> NumberTools,
    private val calculatorOn: StateFlow<Boolean> = MutableStateFlow(true),
    private val timeZones: TimeZoneConverter = TimeZoneConverter(),
    private val datedTimeZones: DatedTimeZoneConverter = DatedTimeZoneConverter(),
    private val dateOffsets: DateOffsetTool = DateOffsetTool(),
) : SearchProvider {
    override val source = SearchSource.Tools

    override fun search(query: SearchQuery): Flow<List<SearchResult>> {
        val text = query.text
        if (TypedValueDetector.isPhoneNumber(text)) return flowOf(emptyList())
        val numbers = tools()
        val answers: List<(String) -> ToolResult?> = listOf(
            { if (calculatorOn.value) numbers.calculator.evaluate(it)?.let(ToolResult::Calculation) else null },
            { numbers.converter.convert(it)?.let(ToolResult::Conversion) },
            { timeZones.convert(it)?.let(ToolResult::TimeZone) },
            { numbers.percentPhrase.evaluate(it)?.let(ToolResult::Calculation) },
            { dateOffsets.answer(it)?.let(ToolResult::DateOffset) },
            { datedTimeZones.convert(it)?.let(ToolResult::TimeZone) },
            { datedTimeZones.difference(it)?.let(ToolResult::TimeZoneDifference) },
        )
        return flowOf(listOfNotNull(answers.firstNotNullOfOrNull { it(text) }))
    }
}
