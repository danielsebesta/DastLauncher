package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowMessage(
    val sender: String,
    val text: String,
    val sentAtMillis: Long,
    val own: Boolean = false,
) {
    override fun toString(): String = "RowMessage(senderChars=${sender.length}, textChars=${text.length}, own=$own)"
}
