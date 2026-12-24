package dev.sebesta.dastlauncher.data.notifications.model

import dev.sebesta.dastlauncher.core.model.MessageAttachment

data class SheetSummary(
    val title: String = "",
    val text: String = "",
    val own: Boolean = false,
    val sender: String = "",
    val attachment: MessageAttachment? = null,
) {
    override fun toString(): String =
        "SheetSummary(titleChars=${title.length}, textChars=${text.length}, own=$own, " +
            "hasSender=${sender.isNotEmpty()}, attachment=$attachment)"
}
