package dev.sebesta.dastlauncher.feature.home.gesture

import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.gestures.HomePressResolver
import dev.sebesta.dastlauncher.core.gestures.HomePressResult
import dev.sebesta.dastlauncher.core.gestures.HomePressSituation

/**
 * Turns a Home press into what home does, with the priority of the gestures spec rule 13 and the 1500 ms settled
 * test of rule 13.3 (decision D3). Rule 14 holds either way: every Home press restarts the settle window, so a
 * second press never runs the binding and the binding cannot run twice in a row.
 *
 * [clock] is the app's monotonic clock in production and a manually advanced fake in tests.
 */
class HomePressDecider(
    private val clock: () -> Long,
    private val settle: HomeSettleWindow = HomeSettleWindow(clock),
    private val resolver: HomePressResolver = HomePressResolver(),
) {
    /**
     * Home came to the front, an overlay closed, the column returned to its start, or a touch on home ended:
     * every one of them breaks the settle (rule 13.3).
     */
    fun onUnsettled() = settle.reset()

    fun onHomePressed(situation: HomePressSituation, bindings: GestureBindings): HomePressDecision {
        val settled = settle.isSettled()
        val result = resolver.onHomePressed(situation, clock())
        settle.reset()
        return when (result) {
            HomePressResult.ReturnToHomeClosingSettings -> HomePressDecision.CloseSettings

            HomePressResult.CloseOverlaysToHome -> HomePressDecision.CloseOverlays

            HomePressResult.ShowHomeAtRest, HomePressResult.IgnoredWithinDebounce ->
                HomePressDecision.ShowHomeAtRest

            HomePressResult.RunHomeWhileHomeBinding -> binding(bindings, settled)
        }
    }

    private fun binding(bindings: GestureBindings, settled: Boolean): HomePressDecision {
        val action = bindings[ConfigurableGesture.HomeWhileHome]
        return if (settled && action != GestureAction.Nothing) {
            HomePressDecision.Run(action)
        } else {
            HomePressDecision.ShowHomeAtRest
        }
    }
}
