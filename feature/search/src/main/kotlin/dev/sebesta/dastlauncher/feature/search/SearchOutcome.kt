package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage

internal sealed interface SearchOutcome {
    data class Opened(val usageKey: UsageKey? = null) : SearchOutcome

    data class Kept(val message: SearchMessage?) : SearchOutcome
}
