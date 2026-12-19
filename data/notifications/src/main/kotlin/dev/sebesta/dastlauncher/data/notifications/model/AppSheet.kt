package dev.sebesta.dastlauncher.data.notifications.model

data class AppSheet(
    val packageName: String,
    val profile: ProfileRef,
    val primary: List<SheetEntry>,
    val silent: List<SheetEntry>,
) {
    override fun toString(): String =
        "AppSheet(profile=${profile.kind}, primary=${primary.size}, silent=${silent.size})"
}
