package dev.sebesta.dastlauncher.core.inbox

/** App-sheet notifications, newest first, with silent ones below the others. */
data class AppSheet(
    val packageName: String,
    val profile: ProfileRef,
    val primary: List<SheetEntry>,
    val silent: List<SheetEntry>,
) {
    /** Notifications spec rule 36: the package stays out, and the cards print themselves through their redaction. */
    override fun toString(): String =
        "AppSheet(profile=${profile.kind}, primary=${primary.size}, silent=${silent.size})"
}
