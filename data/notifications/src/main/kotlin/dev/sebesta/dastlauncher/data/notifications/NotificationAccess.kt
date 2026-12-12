package dev.sebesta.dastlauncher.data.notifications

import kotlinx.coroutines.flow.Flow

/**
 * Whether the system lets DastLauncher read notifications (spec §2.1).
 *
 * Nothing else in the launcher asks for this access: features reach it through their own switches, and every surface
 * falls back to its "no access" state while [granted] is false.
 */
interface NotificationAccess {
    val granted: Flow<Boolean>

    /**
     * Reads the grant again. The system reports no change of its own, so callers refresh when the user comes back from
     * the system page.
     */
    fun refresh()

    /**
     * Asks the system to bind the listener again, for whenever battery management stopped it (spec §2.1 rule 7).
     * Call it from Home on start; a listener that is already bound is unaffected.
     */
    fun rebind()
}
