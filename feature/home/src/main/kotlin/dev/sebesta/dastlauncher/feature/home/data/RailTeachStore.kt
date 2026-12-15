package dev.sebesta.dastlauncher.feature.home.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * How many showings the rail teach hint (parity O4) may play before it leaves the user alone. It is a
 * first-run teacher, so a few chances are enough; a showing that is interrupted by leaving home does not
 * count and simply plays again next time.
 */
internal const val RAIL_TEACH_MAX_SHOWINGS = 3

/**
 * The rail teach hint's finished showings (parity O4). A showing ends when the user touches the rail or the
 * loops run out; while the count is below [RAIL_TEACH_MAX_SHOWINGS] the hint may show once per start.
 */
internal interface RailTeachStore {
    /** How many showings have finished; the hint is eligible while this is below [RAIL_TEACH_MAX_SHOWINGS]. */
    val timesShown: Flow<Int>

    /** Counts one finished showing. */
    fun recordShown()
}

/**
 * The idle store reports the hint as already spent, so a view model built without one (tests that do not
 * care about the hint) never shows it.
 */
internal object IdleRailTeachStore : RailTeachStore {
    override val timesShown: Flow<Int> = flowOf(RAIL_TEACH_MAX_SHOWINGS)

    override fun recordShown() = Unit
}
