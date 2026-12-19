package dev.sebesta.dastlauncher.data.notifications.model

data class SheetReply(
    val id: String,
    val label: String,
    val choices: List<String> = emptyList(),
) {
    override fun toString(): String = "SheetReply(labelChars=${label.length}, choices=${choices.size})"
}
