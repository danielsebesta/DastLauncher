package dev.sebesta.dastlauncher.data.notifications.model

/**
 * The reply affordance of one card, as the Row popup draws it. [label] is the input's own label, notification
 * content, so [toString] prints only its length (spec §2.8); the intent and the RemoteInput behind it never
 * leave the notifications module.
 */
data class SheetReply(
    val id: String,
    val label: String,
) {
    override fun toString(): String = "SheetReply(labelChars=${label.length})"
}
