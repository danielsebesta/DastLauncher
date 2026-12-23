package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spanned
import android.text.style.StyleSpan
import android.text.style.TextAppearanceSpan
import dev.sebesta.dastlauncher.data.notifications.inbox.InboxLine

internal object InboxLineReader {
    fun read(extras: Bundle?): List<InboxLine> =
        runCatching { extras?.getCharSequenceArray(Notification.EXTRA_TEXT_LINES) }.getOrNull().orEmpty()
            .filterNot { it.isNullOrBlank() }
            .map(::lineOf)

    private fun lineOf(line: CharSequence): InboxLine {
        val end = (line as? Spanned)?.let(::leadEnd) ?: 0
        val lead = line.take(end).toString().trim()
        val text = line.drop(end).toString().trim().trimStart(*SEPARATORS).trim()
        return if (lead.isEmpty() || text.isEmpty()) InboxLine("", line.toString().trim()) else InboxLine(lead, text)
    }

    private fun leadEnd(line: Spanned): Int? = line.getSpans(0, line.length, Any::class.java)
        .filter { it is TextAppearanceSpan || (it is StyleSpan && it.style and Typeface.BOLD != 0) }
        .filter { line.getSpanStart(it) == 0 }
        .minOfOrNull { line.getSpanEnd(it) }

    private val SEPARATORS = charArrayOf(':', '-', '\u2013', '\u2014', '\u00b7')
}
