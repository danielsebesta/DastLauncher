package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.ui.R

@Composable
fun attachmentLabel(attachment: MessageAttachment): String = stringResource(
    when (attachment) {
        MessageAttachment.Image -> R.string.ui_attachment_photo
        MessageAttachment.Audio -> R.string.ui_attachment_voice
        MessageAttachment.Other -> R.string.ui_attachment_file
    },
)
