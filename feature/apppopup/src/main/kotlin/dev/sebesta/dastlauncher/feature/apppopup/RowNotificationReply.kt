package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowNotificationReply(
    val id: String,
    val label: String,
    val choices: List<String> = emptyList(),
    val freeForm: Boolean = true,
    val editChoices: Boolean = false,
) {
    override fun toString(): String =
        "RowNotificationReply(labelChars=${label.length}, choices=${choices.size}, freeForm=$freeForm)"
}
