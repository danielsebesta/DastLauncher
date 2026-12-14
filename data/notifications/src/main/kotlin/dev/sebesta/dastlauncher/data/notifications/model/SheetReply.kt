package dev.sebesta.dastlauncher.data.notifications.model

/**
 * The reply affordance of one card, as the Row popup draws it. [label] is the input's own label and [choices]
 * its quick-reply options; both are notification content, so [toString] prints only lengths (spec §2.8); the
 * intent and the RemoteInput behind them never leave the notifications module.
 */
data class SheetReply(
    val id: String,
    val label: String,
    val choices: List<String> = emptyList(),
) {
    override fun toString(): String = "SheetReply(labelChars=${label.length}, choices=${choices.size})"
}
