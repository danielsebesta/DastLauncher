package dev.sebesta.dastlauncher.core.gestures

object SearchLockOut {
    fun hasOpenSearchBinding(bindings: GestureBindings): Boolean =
        bindings.actions().any { it == GestureAction.OpenSearch }

    fun isSearchReachable(bindings: GestureBindings, glanceSearchButtonOn: Boolean): Boolean =
        glanceSearchButtonOn || hasOpenSearchBinding(bindings)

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

    fun glanceSearchButtonAllowed(bindings: GestureBindings, enabled: Boolean): Boolean =
        enabled || hasOpenSearchBinding(bindings)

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
