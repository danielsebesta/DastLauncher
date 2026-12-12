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
    /** Never the labels: a Private Space app's shortcut may not reach a log line (app index spec rule 65). */
    override fun toString(): String = "AppShortcut(rank=$rank, isManifest=$isManifest, isEnabled=$isEnabled)"
}
