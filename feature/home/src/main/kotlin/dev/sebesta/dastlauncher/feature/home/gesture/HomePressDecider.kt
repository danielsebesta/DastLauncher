package dev.sebesta.dastlauncher.feature.home.gesture

import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.gestures.HomePressResolver
import dev.sebesta.dastlauncher.core.gestures.HomePressResult
import dev.sebesta.dastlauncher.core.gestures.HomePressSituation

class HomePressDecider(
    private val clock: () -> Long,
    private val settle: HomeSettleWindow = HomeSettleWindow(clock),
    private val resolver: HomePressResolver = HomePressResolver(),
) {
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
