package dev.sebesta.dastlauncher.data.icons.resolve

internal object ComponentInfoText {
    const val PREFIX = "ComponentInfo{"

    fun isWellFormed(text: String): Boolean {
        if (!text.startsWith(PREFIX)) return isGenericKey(text)
        val slash = text.indexOf('/', PREFIX.length)
        val close = text.indexOf('}', PREFIX.length)
        val named = slash > PREFIX.length && close > slash + 1
        return named && text.indexOf('{', PREFIX.length) < 0 && isSuffix(text.substring(close + 1))
    }

    private fun isSuffix(text: String): Boolean = text.isEmpty() || isGenericKey(text)

    private fun isGenericKey(text: String): Boolean =
        text.length > 1 && text[0] == ':' && text[1] in 'A'..'Z' && (2 until text.length).all { isKeyPart(text[it]) }

    private fun isKeyPart(char: Char): Boolean = char in 'A'..'Z' || char in '0'..'9' || char == '_'
}
