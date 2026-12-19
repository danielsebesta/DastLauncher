package dev.sebesta.dastlauncher.feature.settings.ui

internal object AccentHex {
    private const val DIGITS = 6
    private const val RGB_MASK = 0xFFFFFF
    private const val OPAQUE = 0xFF000000.toInt()
    private val Pattern = Regex("#?([0-9a-fA-F]{$DIGITS})")

    fun parse(text: String): Int? {
        val digits = Pattern.matchEntire(text.trim())?.groupValues?.get(1) ?: return null
        return OPAQUE or digits.toInt(radix = 16)
    }

    fun format(argb: Int): String = "%06X".format(argb and RGB_MASK)
}
