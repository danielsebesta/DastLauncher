package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.ui.R

@Composable
fun previewLine(text: String, own: Boolean, sender: String, attachment: MessageAttachment?): String {
    val label = attachment?.let { attachmentLabel(it) }.orEmpty()
    val shown = text.ifEmpty { if (sender.isEmpty()) label else "$sender: $label" }
    return if (own) stringResource(R.string.ui_preview_own_message, shown) else shown
}
