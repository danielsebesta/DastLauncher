package dev.sebesta.dastlauncher.data.search.typed

/** Recognises the three kinds of typed value by their shape alone. */
object TypedValueDetector {
    private const val MIN_PHONE_DIGITS = 3
    private const val MAX_PHONE_DIGITS = 15
    private const val LONG_PHONE_DIGITS = 7
    private const val MAX_LENGTH = 1024

    private val phoneShape = Regex("""^\+?[0-9 \u00A0()\-]+$""")
    private const val LABEL = """[\p{L}\p{N}](?:[\p{L}\p{N}-]*[\p{L}\p{N}])?"""
    private const val HOST = """(?:$LABEL\.)+\p{L}{2,24}"""
    private val email = Regex("""^[\p{L}\p{N}._%+\-]+@$HOST$""")
    private val bareUrl = Regex("""^$HOST(?:[/?#]\S*)?$""")
    private val schemeUrl = Regex("""^https?://\S+$""", RegexOption.IGNORE_CASE)

    fun detect(text: String): TypedValue? {
        val token = text.trim()
        // The host pattern backtracks over every label; a pasted wall of dots must not reach it.
        if (token.length > MAX_LENGTH) return null
        return when {
            isPhoneNumber(token) -> TypedValue.PhoneNumber(token)
            email.matches(token) -> TypedValue.EmailAddress(token)
            schemeUrl.matches(token) -> TypedValue.Url(token)
            bareUrl.matches(token) -> TypedValue.Url("https://$token")
            else -> null
        }
    }

    /**
     * Whether the text is a phone number and never a calculation. With 7 or more digits, or a leading "+", it is
     * one even when it contains hyphens ("777-123-456"). With fewer it is a calculation if it contains a hyphen
     * ("100-50") and a phone number otherwise ("112").
     */
    fun isPhoneNumber(text: String): Boolean {
        val token = text.trim()
        if (token.length > MAX_LENGTH) return false
        if (!phoneShape.matches(token)) return false
        val digits = token.count { it in '0'..'9' }
        if (digits !in MIN_PHONE_DIGITS..MAX_PHONE_DIGITS) return false
        return token.startsWith('+') || digits >= LONG_PHONE_DIGITS || '-' !in token
    }
}
