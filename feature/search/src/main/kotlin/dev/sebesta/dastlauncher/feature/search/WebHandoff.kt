package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.canAcknowledgeWebTarget
import dev.sebesta.dastlauncher.data.search.typed.BangParser
import dev.sebesta.dastlauncher.data.search.typed.WebEngine

/** Whether typed text may be handed to one engine. */
internal enum class WebHandoff {
    /** The user has already allowed this engine. */
    Send,

    /** Ask once, naming this engine, before anything leaves the device. */
    Ask,

    /** The none engine: nothing is sent and no note is shown. */
    Never,
}

/** [engineId] is acknowledged on its own. The none engine never sends, even if its id was stored. */
internal fun webHandoff(engineId: String, acknowledgedIds: Set<String>): WebHandoff = when {
    engineId == WebEngine.None.id -> WebHandoff.Never
    engineId in acknowledgedIds -> WebHandoff.Send
    else -> WebHandoff.Ask
}

/**
 * The name a privacy note and the sent chip use. Null for the none engine and for an id that is neither a shipped
 * engine nor a bundled bang, so a confirmation cannot send.
 */
internal fun webTargetName(engineId: String): String? {
    if (!canAcknowledgeWebTarget(engineId)) return null
    return WebEngine.byId(engineId)?.name ?: BangParser.siteName(engineId)
}
