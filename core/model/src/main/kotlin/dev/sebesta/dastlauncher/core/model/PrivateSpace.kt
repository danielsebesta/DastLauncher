package dev.sebesta.dastlauncher.core.model

/**
 * The private profile (Android 15+), present only while DastLauncher is the home app.
 *
 * @property entries the private apps in list order; always empty while [isLocked].
 * @property isHiddenWhenLocked the system's own "hide when locked" setting, or null where the system does not expose
 *   it (Android 15), in which case DastLauncher's own setting applies.
 */
data class PrivateSpace(
    val serial: Long,
    val isLocked: Boolean,
    val isHiddenWhenLocked: Boolean?,
    val entries: List<AppEntry>,
) {
    /**
     * The count and the flags only: the labels of the private apps are never printed, so nothing of the space can reach
     * a log line, an exception message or a test-failure message (app index spec rule 65, AGENTS.md hard rule 3).
     */
    override fun toString(): String =
        "PrivateSpace(serial=$serial, isLocked=$isLocked, isHiddenWhenLocked=$isHiddenWhenLocked, " +
            "entryCount=${entries.size})"
}
