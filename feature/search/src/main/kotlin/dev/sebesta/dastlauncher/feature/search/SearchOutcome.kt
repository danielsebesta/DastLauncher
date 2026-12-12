package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage

/** What came of opening a result row, a chip or the best match. */
internal sealed interface SearchOutcome {
    /** It opened, so search closes and discards the text; [usageKey] is the opening to record, if any (rule 23). */
    data class Opened(val usageKey: UsageKey? = null) : SearchOutcome

    /** Search stays open; [message] is a snackbar to show, or null when the user needs no telling (section 3). */
    data class Kept(val message: SearchMessage?) : SearchOutcome
}
