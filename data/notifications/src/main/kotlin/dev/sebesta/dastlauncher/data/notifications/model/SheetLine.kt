package dev.sebesta.dastlauncher.data.notifications.model

data class SheetLine(
    val lead: String,
    val text: String,
) {
    override fun toString(): String = "SheetLine(leadChars=${lead.length}, textChars=${text.length})"
}
