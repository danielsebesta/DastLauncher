package dev.sebesta.dastlauncher.data.search.tools

internal class ExpressionEcho(
    private val numbers: NumberScanner,
    private val numberLocale: NumberLocale,
    private val formatter: NumberFormatter,
) {
    private val names = NameScanner()

    fun of(text: String): String {
        val echoed = StringBuilder(text.length)
        val functionBrackets = ArrayList<Boolean>()
        var functionPending = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            val separatedCall = numberLocale.decimal != ',' && functionBrackets.lastOrNull() == true
            when {
                c == ',' && separatedCall -> {
                    echoed.append(c)
                    functionPending = false
                    i++
                }

                c.isLetter() -> {
                    val end = letterRunEnd(text, i)
                    echoed.append(text, i, end)
                    functionPending = endsWithFunction(text.substring(i, end).lowercase())
                    i = end
                }

                else -> {
                    val step = echoOther(text, i, echoed, functionBrackets, functionPending, separatedCall)
                    functionPending = step.second
                    i = step.first
                }
            }
        }
        return echoed.toString()
    }

    private fun echoOther(
        text: String,
        at: Int,
        echoed: StringBuilder,
        functionBrackets: MutableList<Boolean>,
        functionPending: Boolean,
        separatedCall: Boolean,
    ): Pair<Int, Boolean> {
        val c = text[at]
        val startsNumber = c.isDigit() || ((c == '.' || c == ',') && text.getOrNull(at + 1)?.isDigit() == true)
        val prefixed = PrefixedInteger.scan(text, at)
        if (prefixed != null) {
            echoed.append(text, at, prefixed.end)
            return prefixed.end to false
        }
        val scanned = if (startsNumber) numbers.scan(text, at, separatedCall) else null
        if (scanned != null) {
            echoed.append(formatter.formatExact(scanned.value))
            return scanned.end to false
        }
        echoed.append(c)
        return (at + 1) to echoBracket(c, functionBrackets, functionPending)
    }

    private fun echoBracket(c: Char, functionBrackets: MutableList<Boolean>, functionPending: Boolean): Boolean {
        when (c) {
            '(' -> functionBrackets += functionPending
            ')' -> if (functionBrackets.isNotEmpty()) functionBrackets.removeAt(functionBrackets.lastIndex)
        }
        return false
    }

    private fun endsWithFunction(word: String): Boolean {
        val scanned = ArrayList<Token>()
        return names.scan(word, scanned) && scanned.lastOrNull() is Token.Function
    }
}
