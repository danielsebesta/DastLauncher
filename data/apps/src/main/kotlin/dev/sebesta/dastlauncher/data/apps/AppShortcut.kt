package dev.sebesta.dastlauncher.data.apps

class AppShortcut(
    val id: String,
    val shortLabel: String,
    val longLabel: String,
    val rank: Int,
    val isManifest: Boolean,
    val isEnabled: Boolean,
) {
    override fun toString(): String = "AppShortcut(count=1)"
}
