package dev.sebesta.dastlauncher.data.notifications.model

data class SheetAction(
    val id: String,
    val label: String,
) {
    override fun toString(): String = "SheetAction(labelChars=${label.length})"
}
