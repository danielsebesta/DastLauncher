package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.data.search.tools.DateOffsetResult
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneDifferenceResult
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneResult

sealed interface ToolResult : SearchResult {
    override val source: SearchSource get() = SearchSource.Tools

    val leads: Boolean get() = true

    data class Calculation(val result: CalculatorResult) : ToolResult {
        override val id: String get() = "calculator"
    }

    data class Conversion(val result: ConversionResult) : ToolResult {
        override val id: String get() = "converter"

        override val leads: Boolean get() = result.hasTarget
    }

    data class TimeZone(val result: TimeZoneResult) : ToolResult {
        override val id: String get() = "timezone"
    }

    data class DateOffset(val result: DateOffsetResult) : ToolResult {
        override val id: String get() = "date-offset"
    }

    data class TimeZoneDifference(val result: TimeZoneDifferenceResult) : ToolResult {
        override val id: String get() = "timezone-difference"
    }
}
