package dev.sebesta.dastlauncher.data.notifications.inbox

internal data class InboxLine(
    val lead: String,
    val text: String,
) {
    override fun toString(): String = "InboxLine(leadChars=${lead.length}, textChars=${text.length})"
}
