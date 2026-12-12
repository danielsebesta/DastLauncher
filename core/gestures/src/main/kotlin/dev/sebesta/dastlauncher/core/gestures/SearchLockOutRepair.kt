package dev.sebesta.dastlauncher.core.gestures

/**
 * Result of repairing a configuration that would hide search.
 * When [repaired] is true the glance search button was turned on; callers surface a "Needs attention" entry.
 */
data class SearchLockOutRepair(
    val bindings: GestureBindings,
    val glanceSearchButtonOn: Boolean,
    val repaired: Boolean,
)
