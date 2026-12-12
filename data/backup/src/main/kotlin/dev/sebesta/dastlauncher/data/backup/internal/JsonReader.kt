package dev.sebesta.dastlauncher.data.backup.internal

private const val MAX_JSON_DEPTH: Int = 32
private const val HEX_BASE: Int = 16
private const val HEX_LETTER: Int = 10
private const val UNICODE_DIGITS: Int = 4

internal fun parseJson(text: String): JsonValue {
    val cursor = JsonCursor(text)
    val value = readValue(cursor, 0)
    cursor.skipWs()
    if (cursor.index != text.length) jsonFail("trailing")
    return value
}

internal class JsonCursor(val text: String) {
    var index: Int = 0

    fun peek(): Char? = text.getOrNull(index)

    fun skipWs() {
        var char = peek()
        while (char != null && char <= ' ') {
            val blank = char == ' ' || char == '\t'
            val line = char == '\n' || char == '\r'
            if (!blank && !line) break
            index += 1
            char = peek()
        }
    }

    fun expect(char: Char) {
        if (peek() != char) jsonFail("expected $char")
        index += 1
    }
}

private fun readValue(cursor: JsonCursor, depth: Int): JsonValue {
    if (depth > MAX_JSON_DEPTH) jsonFail("nesting")
    cursor.skipWs()
    val char = cursor.peek() ?: jsonFail("value")
    return if (char == '-' || char in '0'..'9') {
        readNumber(cursor)
    } else {
        when (char) {
            '"' -> JsonValue.Str(readString(cursor))
            '{' -> readObject(cursor, depth + 1)
            '[' -> readArray(cursor, depth + 1)
            't' -> readLiteral(cursor, "true", JsonValue.Bool(true))
            'f' -> readLiteral(cursor, "false", JsonValue.Bool(false))
            'n' -> readLiteral(cursor, "null", JsonValue.Null)
            else -> jsonFail("value")
        }
    }
}

private fun readLiteral(cursor: JsonCursor, expected: String, value: JsonValue): JsonValue {
    expected.forEach { char ->
        if (cursor.peek() != char) jsonFail("literal")
        cursor.index += 1
    }
    return value
}

private fun readObject(cursor: JsonCursor, depth: Int): JsonValue.Obj {
    cursor.expect('{')
    val fields = linkedMapOf<String, JsonValue>()
    var expectValue = true
    while (expectValue) {
        cursor.skipWs()
        if (cursor.peek() == '}' && fields.isEmpty()) {
            expectValue = false
        } else {
            val key = readString(cursor)
            if (fields.containsKey(key)) jsonFail("duplicate key")
            cursor.skipWs()
            cursor.expect(':')
            fields[key] = readValue(cursor, depth + 1)
            cursor.skipWs()
            when (cursor.peek()) {
                ',' -> cursor.index += 1
                '}' -> expectValue = false
                else -> jsonFail("object")
            }
        }
    }
    cursor.expect('}')
    return JsonValue.Obj(fields)
}

private fun readArray(cursor: JsonCursor, depth: Int): JsonValue.Arr {
    cursor.expect('[')
    val values = mutableListOf<JsonValue>()
    var expectValue = true
    while (expectValue) {
        cursor.skipWs()
        if (cursor.peek() == ']' && values.isEmpty()) {
            expectValue = false
        } else {
            values += readValue(cursor, depth + 1)
            cursor.skipWs()
            when (cursor.peek()) {
                ',' -> cursor.index += 1
                ']' -> expectValue = false
                else -> jsonFail("array")
            }
        }
    }
    cursor.expect(']')
    return JsonValue.Arr(values)
}

private fun readString(cursor: JsonCursor): String {
    cursor.expect('"')
    val builder = StringBuilder()
    var closed = false
    while (!closed) {
        val char = cursor.peek() ?: jsonFail("unterminated string")
        when (char) {
            '"' -> closed = true

            '\\' -> {
                cursor.index += 1
                builder.append(readEscape(cursor))
            }

            else -> {
                if (char < ' ') jsonFail("control")
                builder.append(char)
                cursor.index += 1
            }
        }
    }
    cursor.index += 1
    return builder.toString()
}

private fun readEscape(cursor: JsonCursor): Char {
    val char = cursor.peek() ?: jsonFail("escape")
    cursor.index += 1
    return when (char) {
        '"', '\\', '/' -> char
        'b' -> '\b'
        'f' -> '\u000C'
        'n' -> '\n'
        'r' -> '\r'
        't' -> '\t'
        'u' -> readUnicode(cursor)
        else -> jsonFail("escape")
    }
}

private fun readUnicode(cursor: JsonCursor): Char {
    var code = 0
    repeat(UNICODE_DIGITS) {
        val char = cursor.peek() ?: jsonFail("unicode")
        cursor.index += 1
        val digit = when (char) {
            in '0'..'9' -> char.code - '0'.code
            in 'a'..'f' -> char.code - 'a'.code + HEX_LETTER
            in 'A'..'F' -> char.code - 'A'.code + HEX_LETTER
            else -> jsonFail("unicode")
        }
        code = code * HEX_BASE + digit
    }
    return code.toChar()
}

private fun readNumber(cursor: JsonCursor): JsonValue.Num {
    val start = cursor.index
    if (cursor.peek() == '-') cursor.index += 1
    val first = cursor.peek() ?: jsonFail("number")
    if (first !in '0'..'9') jsonFail("number")
    cursor.index += 1
    if (first != '0') {
        while (cursor.peek() in '0'..'9') cursor.index += 1
    }
    readFraction(cursor)
    readExponent(cursor)
    return JsonValue.Num(cursor.text.substring(start, cursor.index))
}

private fun readFraction(cursor: JsonCursor) {
    if (cursor.peek() != '.') return
    cursor.index += 1
    val fraction = cursor.peek() ?: jsonFail("number")
    if (fraction !in '0'..'9') jsonFail("number")
    while (cursor.peek() in '0'..'9') cursor.index += 1
}

private fun readExponent(cursor: JsonCursor) {
    if (cursor.peek() != 'e' && cursor.peek() != 'E') return
    cursor.index += 1
    if (cursor.peek() == '+' || cursor.peek() == '-') cursor.index += 1
    val exponent = cursor.peek() ?: jsonFail("number")
    if (exponent !in '0'..'9') jsonFail("number")
    while (cursor.peek() in '0'..'9') cursor.index += 1
}
