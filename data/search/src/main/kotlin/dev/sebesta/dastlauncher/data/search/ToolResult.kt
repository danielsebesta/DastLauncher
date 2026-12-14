package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneResult

/** The calculator's or the unit converter's answer. Enter copies it. */
sealed interface ToolResult : SearchResult {
    override val source: SearchSource get() = SearchSource.Tools

    data class Calculation(val result: CalculatorResult) : ToolResult {
        override val id: String get() = "calculator"
    }

    data class Conversion(val result: ConversionResult) : ToolResult {
        override val id: String get() = "converter"
    }

    data class TimeZone(val result: TimeZoneResult) : ToolResult {
        override val id: String get() = "timezone"
    }
}
