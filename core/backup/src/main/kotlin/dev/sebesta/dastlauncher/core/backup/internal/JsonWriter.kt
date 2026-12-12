package dev.sebesta.dastlauncher.core.backup.internal

private const val HEX_WIDTH: Int = 4

internal fun writeJson(value: JsonValue): String {
    val builder = StringBuilder()
    writeValue(value, builder, 0)
    builder.append('\n')
    return builder.toString()
}

private fun writeValue(value: JsonValue, builder: StringBuilder, depth: Int) {
    when (value) {
        JsonValue.Null -> builder.append("null")
        is JsonValue.Bool -> builder.append(if (value.value) "true" else "false")
        is JsonValue.Num -> builder.append(value.raw)
        is JsonValue.Str -> appendString(builder, value.value)
        is JsonValue.Arr -> appendArray(value, builder, depth)
        is JsonValue.Obj -> appendObject(value, builder, depth)
    }
}

private fun appendObject(value: JsonValue.Obj, builder: StringBuilder, depth: Int) {
    if (value.fields.isEmpty()) {
        builder.append("{}")
        return
    }
    builder.append('{')
    var first = true
    for ((key, child) in value.fields) {
        if (!first) builder.append(',')
        first = false
        newline(builder, depth + 1)
        appendString(builder, key)
        builder.append(": ")
        writeValue(child, builder, depth + 1)
    }
    newline(builder, depth)
    builder.append('}')
}

private fun appendArray(value: JsonValue.Arr, builder: StringBuilder, depth: Int) {
    if (value.values.isEmpty()) {
        builder.append("[]")
        return
    }
    builder.append('[')
    var first = true
    for (child in value.values) {
        if (!first) builder.append(',')
        first = false
        newline(builder, depth + 1)
        writeValue(child, builder, depth + 1)
    }
    newline(builder, depth)
    builder.append(']')
}

private fun newline(builder: StringBuilder, depth: Int) {
    builder.append('\n')
    repeat(depth) { builder.append("  ") }
}

private fun appendString(builder: StringBuilder, value: String) {
    builder.append('"')
    value.forEach { char -> appendChar(builder, char) }
    builder.append('"')
}

private fun appendChar(builder: StringBuilder, char: Char) {
    val escaped = when (char) {
        '"' -> "\\\""
        '\\' -> "\\\\"
        '\b' -> "\\b"
        '\u000C' -> "\\f"
        '\n' -> "\\n"
        '\r' -> "\\r"
        '\t' -> "\\t"
        else -> null
    }
    if (escaped != null) {
        builder.append(escaped)
    } else if (char < ' ') {
        builder.append("\\u")
        builder.append(char.code.toString(HEX_RADIX).padStart(HEX_WIDTH, '0'))
    } else {
        builder.append(char)
    }
}

private const val HEX_RADIX: Int = 16
