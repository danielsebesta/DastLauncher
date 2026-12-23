package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowConversation(
    val group: Boolean,
    val messages: List<RowMessage>,
) {
    override fun toString(): String = "RowConversation(group=$group, messages=${messages.size})"
}
