package dev.sebesta.dastlauncher.data.notifications.model

data class SheetReply(
    val id: String,
    val label: String,
    val choices: List<String> = emptyList(),
    val freeForm: Boolean = true,
    val editChoices: Boolean = false,
) {
    override fun toString(): String =
        "SheetReply(labelChars=${label.length}, choices=${choices.size}, freeForm=$freeForm, " +
            "editChoices=$editChoices)"
}
