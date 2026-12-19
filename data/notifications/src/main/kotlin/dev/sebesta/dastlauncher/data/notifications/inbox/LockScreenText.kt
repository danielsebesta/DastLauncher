package dev.sebesta.dastlauncher.data.notifications.inbox

internal fun IncomingNotification.lockScreenTitle(): String? = when {
    flags.secret -> null
    flags.privateVisibility -> content.publicTitle.trim()
    else -> content.title.trim()
}?.takeIf { it.isNotEmpty() }

internal fun IncomingNotification.lockScreenText(): String? = when {
    flags.secret || content.systemRedacted -> null

    flags.privateVisibility -> content.publicBody

    else -> content.messages.lastOrNull { it.text.isNotBlank() }?.text
        ?: content.body.ifBlank { content.bigText }
}?.collapseWhitespace()?.take(MAX_SNIPPET_CHARS)?.takeIf { it.isNotEmpty() }

private const val MAX_SNIPPET_CHARS = 240

private fun String.collapseWhitespace(): String = trim().replace(WHITESPACE_RUN, " ")

private val WHITESPACE_RUN = Regex("\\s+")
