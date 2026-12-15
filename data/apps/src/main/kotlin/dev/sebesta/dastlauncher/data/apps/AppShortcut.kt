package dev.sebesta.dastlauncher.data.apps

/**
 * One shortcut an app publishes for one of its launcher activities.
 *
 * @property id the app's own shortcut id, unique within its package.
 * @property rank the app's order among its shortcuts of the same kind.
 * @property isManifest true when the app declared it in its manifest; false when it is dynamic.
 */
class AppShortcut(
    val id: String,
    val shortLabel: String,
    val longLabel: String,
    val rank: Int,
    val isManifest: Boolean,
    val isEnabled: Boolean,
) {
    /**
     * A type name and a count only. A Private Space shortcut's id and labels must not reach a log line,
     * an exception or a failed assertion (app index spec rule 65).
     */
    override fun toString(): String = "AppShortcut(count=1)"
}
