package dev.sebesta.dastlauncher.feature.home.gesture

import dev.sebesta.dastlauncher.core.gestures.GestureAction

/** What a Home press asked home to do (gestures spec rules 13 and 14). */
sealed interface HomePressDecision {
    /** Rule 13.1: return to home at rest and close settings. */
    data object CloseSettings : HomePressDecision

    /** Rule 13.2: close the overlay or bring the column back to its start. No binding runs. */
    data object CloseOverlays : HomePressDecision

    /** Rule 13.4: show home at rest. No binding runs. */
    data object ShowHomeAtRest : HomePressDecision

    /** Rule 13.3: run the "Home pressed while home" binding. */
    data class Run(val action: GestureAction) : HomePressDecision
}
