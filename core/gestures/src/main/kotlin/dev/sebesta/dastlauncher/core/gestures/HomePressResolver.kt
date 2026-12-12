package dev.sebesta.dastlauncher.core.gestures

/**
 * Applies the Home-while-home priority and the 500 ms debounce after a binding runs.
 * Overlay and settings closes do not start the debounce.
 */
class HomePressResolver {
    private var lastBindingRunAtMs: Long? = null

    fun onHomePressed(situation: HomePressSituation, nowMs: Long): HomePressResult = when (situation) {
        HomePressSituation.SettingsOrOnboardingOpen -> HomePressResult.ReturnToHomeClosingSettings
        HomePressSituation.OverlayOpen -> HomePressResult.CloseOverlaysToHome
        HomePressSituation.ReturningFromElsewhere -> HomePressResult.ShowHomeAtRest
        HomePressSituation.HomeAtRestAlreadyInFront -> homeBinding(nowMs)
    }

    private fun homeBinding(nowMs: Long): HomePressResult {
        if (isWithinDebounce(nowMs)) {
            return HomePressResult.IgnoredWithinDebounce
        }
        lastBindingRunAtMs = nowMs
        return HomePressResult.RunHomeWhileHomeBinding
    }

    private fun isWithinDebounce(nowMs: Long): Boolean {
        val last = lastBindingRunAtMs ?: return false
        return nowMs - last < GestureThresholds.HOME_BINDING_DEBOUNCE_MS
    }
}
