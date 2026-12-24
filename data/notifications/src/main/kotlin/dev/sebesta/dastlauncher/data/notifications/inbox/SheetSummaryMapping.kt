package dev.sebesta.dastlauncher.data.notifications.inbox

import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary

private const val MAX_SUMMARY_CHARS = 240

private val WHITESPACE_RUN = Regex("\\s+")

internal fun IncomingNotification.summary(): SheetSummary {
    val preview = homePreviewText(this)
    val text = if (content.systemRedacted) content.body else preview.text
    return SheetSummary(
        title = preview.title.onOneLine(),
        text = text.onOneLine(),
        own = preview.own,
        sender = preview.sender,
        attachment = preview.attachment,
    )
}

private fun String.onOneLine(): String = trim().replace(WHITESPACE_RUN, " ").take(MAX_SUMMARY_CHARS)
