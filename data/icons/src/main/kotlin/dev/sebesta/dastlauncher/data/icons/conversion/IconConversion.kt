package dev.sebesta.dastlauncher.data.icons.conversion

enum class IconConversionSource {
    Automatic,

    MonochromeLayer,

    AdaptiveForeground,

    ComposedIcon,

    ColourIcon,
}

enum class GlyphPolarity {
    Automatic,

    Normal,

    Inverted,
}

data class IconConversion(
    val source: IconConversionSource = IconConversionSource.Automatic,
    val contrastPercent: Int? = null,
    val outlinePercent: Int = 0,
    val invert: Boolean = false,
    val glyphScalePercent: Int = DEFAULT_GLYPH_SCALE_PERCENT,
    val backgroundTolerancePercent: Int = DEFAULT_TOLERANCE_PERCENT,
    val polarity: GlyphPolarity = GlyphPolarity.Automatic,
) {
    val isNeutral: Boolean get() = this == NEUTRAL

    val makesGlyph: Boolean get() = source != IconConversionSource.ColourIcon

    fun coerced(): IconConversion = copy(
        contrastPercent = contrastPercent?.coerceIn(0, MAX_CONTRAST_PERCENT),
        outlinePercent = outlinePercent.coerceIn(0, MAX_OUTLINE_PERCENT),
        glyphScalePercent = glyphScalePercent.coerceIn(MIN_GLYPH_SCALE_PERCENT, MAX_GLYPH_SCALE_PERCENT),
        backgroundTolerancePercent = backgroundTolerancePercent.coerceIn(0, MAX_TOLERANCE_PERCENT),
    )

    companion object {
        const val MAX_CONTRAST_PERCENT = 100
        const val MAX_OUTLINE_PERCENT = 100
        const val MIN_GLYPH_SCALE_PERCENT = 50
        const val MAX_GLYPH_SCALE_PERCENT = 150
        const val DEFAULT_GLYPH_SCALE_PERCENT = 100
        const val MAX_TOLERANCE_PERCENT = 100
        const val DEFAULT_TOLERANCE_PERCENT = 50

        val NEUTRAL = IconConversion()
    }
}

@Suppress("CyclomaticComplexMethod")
internal object IconConversionCodec {
    private const val PREFIX = "c="
    private const val FIELD_SEPARATOR = ","

    fun encodeSegment(conversion: IconConversion): String? {
        val value = conversion.coerced()
        if (value.isNeutral) return null
        val fields = mutableListOf<String>()
        if (value.source != IconConversionSource.Automatic) fields += "src=${value.source.stored()}"
        value.contrastPercent?.let { fields += "con=$it" }
        if (value.outlinePercent != 0) fields += "out=${value.outlinePercent}"
        if (value.invert) fields += "inv=1"
        if (value.glyphScalePercent != IconConversion.DEFAULT_GLYPH_SCALE_PERCENT) {
            fields += "size=${value.glyphScalePercent}"
        }
        if (value.backgroundTolerancePercent != IconConversion.DEFAULT_TOLERANCE_PERCENT) {
            fields += "tol=${value.backgroundTolerancePercent}"
        }
        if (value.polarity != GlyphPolarity.Automatic) fields += "pol=${value.polarity.stored()}"
        return PREFIX + fields.joinToString(FIELD_SEPARATOR)
    }

    fun decodeSegment(segment: String?): IconConversion {
        if (segment == null || !segment.startsWith(PREFIX)) return IconConversion.NEUTRAL
        var conversion = IconConversion.NEUTRAL
        for (field in segment.removePrefix(PREFIX).split(FIELD_SEPARATOR)) {
            val (key, raw) = field.split("=", limit = 2).let {
                if (it.size == 2) it[0] to it[1] else continue
            }
            conversion = when (key) {
                "src" -> conversion.copy(source = sourceOf(raw))

                "con" -> conversion.copy(contrastPercent = raw.toIntOrNull())

                "out" -> conversion.copy(outlinePercent = raw.toIntOrNull() ?: 0)

                "inv" -> conversion.copy(invert = raw == "1")

                "size" -> conversion.copy(
                    glyphScalePercent = raw.toIntOrNull() ?: IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
                )

                "tol" -> conversion.copy(
                    backgroundTolerancePercent = raw.toIntOrNull() ?: IconConversion.DEFAULT_TOLERANCE_PERCENT,
                )

                "pol" -> conversion.copy(polarity = polarityOf(raw))

                else -> conversion
            }
        }
        return conversion.coerced()
    }

    private fun IconConversionSource.stored(): String = when (this) {
        IconConversionSource.Automatic -> "auto"
        IconConversionSource.MonochromeLayer -> "mono"
        IconConversionSource.AdaptiveForeground -> "fg"
        IconConversionSource.ComposedIcon -> "comp"
        IconConversionSource.ColourIcon -> "colour"
    }

    private fun sourceOf(raw: String): IconConversionSource = when (raw) {
        "mono" -> IconConversionSource.MonochromeLayer
        "fg" -> IconConversionSource.AdaptiveForeground
        "comp" -> IconConversionSource.ComposedIcon
        "colour" -> IconConversionSource.ColourIcon
        else -> IconConversionSource.Automatic
    }

    private fun GlyphPolarity.stored(): String = when (this) {
        GlyphPolarity.Automatic -> "auto"
        GlyphPolarity.Normal -> "normal"
        GlyphPolarity.Inverted -> "inverted"
    }

    private fun polarityOf(raw: String): GlyphPolarity = when (raw) {
        "normal" -> GlyphPolarity.Normal
        "inverted" -> GlyphPolarity.Inverted
        else -> GlyphPolarity.Automatic
    }
}
