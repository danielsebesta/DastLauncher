package dev.sebesta.dastlauncher.core.backup.internal

internal sealed interface JsonValue {
    data object Null : JsonValue

    data class Bool(val value: Boolean) : JsonValue

    data class Num(val raw: String) : JsonValue

    data class Str(val value: String) : JsonValue

    data class Arr(val values: List<JsonValue>) : JsonValue

    data class Obj(val fields: Map<String, JsonValue>) : JsonValue
}

internal fun JsonValue.Obj.string(name: String): String? = (fields[name] as? JsonValue.Str)?.value

internal fun JsonValue.Obj.bool(name: String): Boolean? = (fields[name] as? JsonValue.Bool)?.value

internal fun JsonValue.Obj.int(name: String): Int? = (fields[name] as? JsonValue.Num)?.raw?.toIntOrNull()

internal fun JsonValue.Obj.long(name: String): Long? = (fields[name] as? JsonValue.Num)?.raw?.toLongOrNull()
