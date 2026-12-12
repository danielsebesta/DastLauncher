package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine

/** One row of a block, as the screen draws it. [key] is stable across runs, for the list and for the best match. */
@Immutable
internal sealed interface SearchRow {
    val key: String

    data class App(
        val appId: AppEntryId,
        val label: String,
        val profile: ProfileKind,
        val availability: Availability,
    ) : SearchRow {
        override val key: String get() = "app:${appId.profileSerial}/${appId.packageName}/${appId.activityName}"
    }

    data class Calculation(val result: CalculatorResult) : SearchRow {
        override val key: String get() = CALCULATOR_KEY
    }

    data class Conversion(val lines: List<ConversionLine>) : SearchRow {
        override val key: String get() = CONVERTER_KEY
    }

    companion object {
        const val CALCULATOR_KEY = "tool:calculator"
        const val CONVERTER_KEY = "tool:converter"
    }
}
