package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * The reply affordance of one notification card. [label] is the input's own label, notification content, so
 * [toString] prints only its length (spec §2.8). The intent and the RemoteInput behind it never leave the
 * notifications module; the source runs the reply by [id].
 */
@Immutable
data class RowNotificationReply(
    val id: String,
    val label: String,
) {
    override fun toString(): String = "RowNotificationReply(labelChars=${label.length})"
}
