package dev.sebesta.dastlauncher.data.icons.resolve

internal object ComponentInfoParser {
    fun parse(raw: String): ParsedComponent? {
        val start = raw.indexOf(ComponentInfoText.PREFIX)
        val nameStart = start + ComponentInfoText.PREFIX.length
        val slash = if (start < 0) -1 else raw.indexOf('/', nameStart)
        val close = if (slash < 0) -1 else raw.indexOf('}', nameStart)
        if (close < slash || slash < 0) return null
        val packageName = raw.substring(nameStart, slash).withoutClockTokens().trim()
        val className = completedClass(packageName, raw.substring(slash + 1, close).withoutClockTokens().trim())
        val named = packageName.isNotEmpty() && '{' !in packageName && className.isNotEmpty()
        return if (named) ParsedComponent(packageName, className) else null
    }

    private fun completedClass(packageName: String, rawClass: String): String =
        if (rawClass.startsWith('.')) packageName + rawClass else rawClass

    private fun String.withoutClockTokens(): String {
        if (':' !in this) return this
        val source = this
        return buildString {
            var index = 0
            while (index < source.length) {
                val tokenEnd = source.clockTokenEnd(index)
                if (tokenEnd > index + 1) {
                    index = tokenEnd
                } else {
                    append(source[index++])
                }
            }
        }
    }

    private fun String.clockTokenEnd(start: Int): Int {
        if (this[start] != ':') return start
        var end = start + 1
        while (end < length && this[end] in CLOCK_TOKEN_CHARS) end++
        return end
    }

    private val CLOCK_TOKEN_CHARS = (('a'..'z') + ('A'..'Z') + ('0'..'9') + '_').toSet()
}
