package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchEngine
import dev.sebesta.dastlauncher.data.backup.WebSearchId

private const val MAX_ENGINES: Int = 50
private const val MAX_ENGINE_NAME_LENGTH: Int = 100
private const val MAX_ENGINE_ADDRESS_LENGTH: Int = 2_000

private val builtinIds: Set<String> = setOf(
    WebSearchId.DUCKDUCKGO,
    WebSearchId.STARTPAGE,
    WebSearchId.BRAVE,
    WebSearchId.GOOGLE,
    WebSearchId.BING,
    WebSearchId.SEZNAM,
    WebSearchId.SYSTEM,
)

internal fun standardWebSearch(): WebSearchChoice = WebSearchChoice(
    defaultEngineId = WebSearchId.DUCKDUCKGO,
    engines = standardEngines(),
)

internal fun WebSearchChoice.sanitised(): WebSearchChoice {
    val cleaned = engines.mapNotNull { it.accepted() }.distinctBy { it.id }.take(MAX_ENGINES)
    val listed = if (cleaned.isEmpty()) standardEngines() else cleaned
    val requested = listed.firstOrNull { it.id == defaultEngineId && it.enabled }?.id ?: WebSearchId.DUCKDUCKGO
    val enabledDefault = listed.map { engine ->
        if (engine.id == requested) engine.copy(enabled = true) else engine
    }
    val withDefault = if (enabledDefault.any { it.id == requested }) {
        enabledDefault
    } else {
        listOf(WebSearchEngine(requested, enabled = true, name = null, address = null)) + enabledDefault
    }
    return WebSearchChoice(requested, withDefault)
}

private fun standardEngines(): List<WebSearchEngine> = listOf(
    WebSearchEngine(WebSearchId.DUCKDUCKGO, enabled = true, name = null, address = null),
    WebSearchEngine(WebSearchId.STARTPAGE, enabled = false, name = null, address = null),
    WebSearchEngine(WebSearchId.BRAVE, enabled = false, name = null, address = null),
    WebSearchEngine(WebSearchId.GOOGLE, enabled = false, name = null, address = null),
    WebSearchEngine(WebSearchId.BING, enabled = false, name = null, address = null),
    WebSearchEngine(WebSearchId.SEZNAM, enabled = false, name = null, address = null),
    WebSearchEngine(WebSearchId.SYSTEM, enabled = false, name = null, address = null),
)

private fun WebSearchEngine.accepted(): WebSearchEngine? = when {
    id.isBlank() -> null
    id in builtinIds -> copy(name = null, address = null)
    validCustom(name, address) -> this
    else -> null
}

private fun validCustom(name: String?, address: String?): Boolean {
    val named = !name.isNullOrBlank() && name.length <= MAX_ENGINE_NAME_LENGTH &&
        address != null && address.length <= MAX_ENGINE_ADDRESS_LENGTH
    val schemeOk = address != null && hasWebScheme(address)
    val placeholderOk = address != null && countOf(address, WebSearchId.PLACEHOLDER) == 1
    return named && schemeOk && placeholderOk
}

private fun hasWebScheme(address: String): Boolean {
    val marker = "://"
    val index = address.indexOf(marker)
    if (index <= 0) return false
    val scheme = address.substring(0, index).lowercase()
    return scheme == "https" || scheme == "http"
}

private fun countOf(text: String, needle: String): Int {
    var count = 0
    var start = 0
    var found = text.indexOf(needle, start)
    while (found >= 0) {
        count += 1
        start = found + needle.length
        found = text.indexOf(needle, start)
    }
    return count
}
