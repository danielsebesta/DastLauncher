package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchEngine
import dev.sebesta.dastlauncher.data.backup.WebSearchId

internal fun readWeb(value: JsonValue?): WebRead {
    val obj = value as? JsonValue.Obj
    val parsed = if (obj != null && webShape(obj)) choiceFrom(obj) else null
    val valid = value == null || parsed != null
    val choice = parsed ?: standardWebSearch()
    return WebRead(choice.sanitised(), valid)
}

private fun webShape(obj: JsonValue.Obj): Boolean {
    val enginesOk = when (val engines = obj.fields["engines"]) {
        null, is JsonValue.Null -> true
        is JsonValue.Arr -> engines.values.all { it is JsonValue.Obj }
        else -> false
    }
    val defaultOk = when (val defaultId = obj.fields["defaultEngineId"]) {
        null, is JsonValue.Null, is JsonValue.Str -> true
        else -> false
    }
    return enginesOk && defaultOk
}

private fun choiceFrom(obj: JsonValue.Obj): WebSearchChoice {
    val defaultId = (obj.fields["defaultEngineId"] as? JsonValue.Str)?.value ?: WebSearchId.DUCKDUCKGO
    val engines = (obj.fields["engines"] as? JsonValue.Arr)?.values.orEmpty().mapNotNull { readEngine(it) }
    return WebSearchChoice(defaultId, engines)
}

private fun readEngine(value: JsonValue): WebSearchEngine? {
    val obj = value as? JsonValue.Obj
    val id = obj?.string("id")?.takeIf { it.isNotBlank() }
    val nameField = obj?.fields?.get("name")
    val addressField = obj?.fields?.get("address")
    val nameOk = nameField == null || nameField is JsonValue.Str
    val addressOk = addressField == null || addressField is JsonValue.Str
    return when {
        obj == null || id == null -> null
        !nameOk || !addressOk -> null
        else -> WebSearchEngine(id, obj.bool("enabled") ?: false, obj.string("name"), obj.string("address"))
    }
}
