package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * The reply affordance of one notification card. [label] is the input's own label and [choices] its quick-reply
 * options; both are notification content, so [toString] prints only lengths (spec §2.8). The intent and the
 * RemoteInput behind them never leave the notifications module; the source runs the reply by [id].
 */
@Immutable
data class RowNotificationReply(
    val id: String,
    val label: String,
    val choices: List<String> = emptyList(),
) {
    override fun toString(): String =
        "RowNotificationReply(labelChars=${label.length}, choices=${choices.size})"
}
