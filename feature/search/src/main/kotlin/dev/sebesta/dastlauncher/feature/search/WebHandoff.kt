package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.canAcknowledgeWebTarget
import dev.sebesta.dastlauncher.data.search.typed.BangParser
import dev.sebesta.dastlauncher.data.search.typed.WebEngine

internal enum class WebHandoff {
    Send,

    Ask,

    Never,
}

internal fun webHandoff(engineId: String, acknowledgedIds: Set<String>): WebHandoff = when {
    engineId == WebEngine.None.id -> WebHandoff.Never
    engineId in acknowledgedIds -> WebHandoff.Send
    else -> WebHandoff.Ask
}

internal fun webTargetName(engineId: String): String? {
    if (!canAcknowledgeWebTarget(engineId)) return null
    return WebEngine.byId(engineId)?.name ?: BangParser.siteName(engineId)
}
