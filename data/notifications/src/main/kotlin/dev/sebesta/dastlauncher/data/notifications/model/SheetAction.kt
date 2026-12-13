package dev.sebesta.dastlauncher.data.notifications.model

/**
 * One of a card's own buttons, as the Row popup draws it. [label] is notification content, so [toString] prints
 * only its length (spec §2.8); the intent behind it never leaves the notifications module.
 */
data class SheetAction(
    val id: String,
    val label: String,
) {
    override fun toString(): String = "SheetAction(labelChars=${label.length})"
}
