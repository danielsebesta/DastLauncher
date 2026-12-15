package dev.sebesta.dastlauncher.data.notifications.inbox

/**
 * What a lock screen would show as the title: nothing for a secret notification, the public version's title for a
 * private one, and the title itself for a public one.
 */
internal fun IncomingNotification.lockScreenTitle(): String? = when {
    flags.secret -> null
    flags.privateVisibility -> content.publicTitle.trim()
    else -> content.title.trim()
}?.takeIf { it.isNotEmpty() }

/**
 * What a lock screen would show under the title, on one line: nothing for a secret or system-redacted notification,
 * the public version's text for a private one, and the newest message or the text of a public one.
 */
internal fun IncomingNotification.lockScreenText(): String? = when {
    flags.secret || content.systemRedacted -> null

    flags.privateVisibility -> content.publicBody

    else -> content.messages.lastOrNull { it.text.isNotBlank() }?.text
        ?: content.body.ifBlank { content.bigText }
}?.collapseWhitespace()?.take(MAX_SNIPPET_CHARS)?.takeIf { it.isNotEmpty() }

private const val MAX_SNIPPET_CHARS = 240

private fun String.collapseWhitespace(): String = trim().replace(WHITESPACE_RUN, " ")

private val WHITESPACE_RUN = Regex("\\s+")
