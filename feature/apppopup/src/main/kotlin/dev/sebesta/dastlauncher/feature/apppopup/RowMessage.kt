package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.MessageAttachment

@Immutable
data class RowMessage(
    val sender: String,
    val text: String,
    val sentAtMillis: Long,
    val own: Boolean = false,
    val attachment: MessageAttachment? = null,
) {
    override fun toString(): String =
        "RowMessage(senderChars=${sender.length}, textChars=${text.length}, own=$own, attachment=$attachment)"
}
