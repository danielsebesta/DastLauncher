package dev.sebesta.dastlauncher.core.gestures

/**
 * Search stays reachable while at least one Open search binding or the glance search button is on.
 * Settings have routes outside the binding map, so every binding may be [GestureAction.Nothing].
 */
object SearchLockOut {
    fun hasOpenSearchBinding(bindings: GestureBindings): Boolean =
        bindings.actions().any { it == GestureAction.OpenSearch }

    fun isSearchReachable(bindings: GestureBindings, glanceSearchButtonOn: Boolean): Boolean =
        glanceSearchButtonOn || hasOpenSearchBinding(bindings)

    /**
     * Settings refusal: rebinding the last Open search gesture is blocked when the glance button is off.
     * The proposed binding map is left unchanged by the caller when this returns [RebindDecision.Refused].
     */
    fun decideRebind(
        current: GestureBindings,
        gesture: ConfigurableGesture,
        newAction: GestureAction,
        glanceSearchButtonOn: Boolean,
    ): RebindDecision {
        val proposed = current.with(gesture, newAction)
        if (isSearchReachable(proposed, glanceSearchButtonOn)) {
            return RebindDecision.Allowed(proposed)
        }
        return RebindDecision.Refused
    }

    /**
     * Turning the glance search button off is refused when no binding opens search.
     * Turning it on is always allowed.
     */
    fun glanceSearchButtonAllowed(bindings: GestureBindings, enabled: Boolean): Boolean =
        enabled || hasOpenSearchBinding(bindings)

    /**
     * Import, reset and damaged-file repair: turn the glance search button on when nothing opens search.
     * Bindings are left as they are; settings stay reachable through their non-gesture routes.
     */
    fun repair(
        bindings: GestureBindings,
        glanceSearchButtonOn: Boolean,
    ): SearchLockOutRepair {
        if (isSearchReachable(bindings, glanceSearchButtonOn)) {
            return SearchLockOutRepair(
                bindings = bindings,
                glanceSearchButtonOn = glanceSearchButtonOn,
                repaired = false,
            )
        }
        return SearchLockOutRepair(
            bindings = bindings,
            glanceSearchButtonOn = true,
            repaired = true,
        )
    }
}
