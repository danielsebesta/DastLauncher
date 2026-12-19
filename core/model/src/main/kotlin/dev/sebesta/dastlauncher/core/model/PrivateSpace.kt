package dev.sebesta.dastlauncher.core.model

data class PrivateSpace(
    val serial: Long,
    val isLocked: Boolean,
    val isHiddenWhenLocked: Boolean?,
    val entries: List<AppEntry>,
) {
    override fun toString(): String =
        "PrivateSpace(serial=$serial, isLocked=$isLocked, isHiddenWhenLocked=$isHiddenWhenLocked, " +
            "entryCount=${entries.size})"
}
