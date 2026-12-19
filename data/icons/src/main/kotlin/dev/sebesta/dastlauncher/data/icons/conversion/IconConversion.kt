package dev.sebesta.dastlauncher.data.icons.conversion

/** Where the glyph of one converted icon comes from. */
enum class IconConversionSource {
    /** Monochrome layer when the app ships one, else the adaptive foreground, else the composed icon. */
    Automatic,

    /** Only the adaptive icon's monochrome layer; without one the conversion falls back as [Automatic]. */
    MonochromeLayer,

    /** Only the adaptive foreground layer, extracted as a glyph. */
    AdaptiveForeground,

    /** The composed colour icon with its plate removed by extraction, even when a monochrome layer exists. */
    ComposedIcon,

    /** No glyph: the colour icon itself, with contrast and inversion applied. */
    ColourIcon,
}

/** Which side of an extracted glyph is the drawing and which is the plate. */
enum class GlyphPolarity {
    /** The extractor decides from coverage, as it always has. */
    Automatic,

    /** The plate is removed and what remains is the glyph, even when that is a solid block. */
    Normal,

    /** The plate becomes the glyph and the drawing is cut out of it. */
    Inverted,
}

/**
 * How one app's icon is reworked, on top of the global icon tweaks. Every field at its default means the
 * icon renders exactly as it did before per-icon settings existed, so a neutral conversion is never stored.
 *
 * @param source where the glyph comes from; see [IconConversionSource].
 * @param contrastPercent contrast override, 0 to [MAX_CONTRAST_PERCENT], or null to inherit the global
 *   tweak. On a colour icon it pushes colours apart; on an extracted glyph it tightens the soft edge.
 * @param outlinePercent how much the glyph is thickened, 0 (as extracted) to [MAX_OUTLINE_PERCENT]. The
 *   thickening is a dilation of the alpha mask, so thin strokes survive at list size; it never adds a
 *   second colour or a ring around the plate.
 * @param invert swaps light and dark in a colour icon. It does not touch a glyph's alpha; that is
 *   [polarity].
 * @param glyphScalePercent glyph size against the optically normalised size: [DEFAULT_GLYPH_SCALE_PERCENT]
 *   is the automatic size every themed glyph shares, lower shrinks this one glyph, higher grows it up to
 *   the shape's safe zone. Setting it by hand overrides the automatic normalisation for this icon only.
 * @param backgroundTolerancePercent how eagerly extraction treats a colour as plate:
 *   [DEFAULT_TOLERANCE_PERCENT] is the extractor's own tolerance, lower keeps more of the plate's colour
 *   family in the glyph, higher removes more of it.
 * @param polarity which side of the extraction is the glyph; see [GlyphPolarity].
 */
data class IconConversion(
    val source: IconConversionSource = IconConversionSource.Automatic,
    val contrastPercent: Int? = null,
    val outlinePercent: Int = 0,
    val invert: Boolean = false,
    val glyphScalePercent: Int = DEFAULT_GLYPH_SCALE_PERCENT,
    val backgroundTolerancePercent: Int = DEFAULT_TOLERANCE_PERCENT,
    val polarity: GlyphPolarity = GlyphPolarity.Automatic,
) {
    /** True when this conversion changes nothing and must not be stored. */
    val isNeutral: Boolean get() = this == NEUTRAL

    /** True when the result is a tinted glyph rather than the colour icon. */
    val makesGlyph: Boolean get() = source != IconConversionSource.ColourIcon

    /** This conversion with every value inside its range, for values that arrived from storage or backup. */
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

        /** The reset value: automatic source, inherited contrast, automatic size and tolerance. */
        val NEUTRAL = IconConversion()
    }
}

/**
 * The stored form of a conversion, one short segment appended to a choice row. Only fields that differ
 * from neutral are written, in a fixed order, so a row stays readable and a future field can join the end
 * without breaking older readers, which ignore segments they do not know.
 */
@Suppress("CyclomaticComplexMethod")
internal object IconConversionCodec {
    private const val PREFIX = "c="
    private const val FIELD_SEPARATOR = ","

    /** The segment for [conversion], or null when it is neutral and nothing needs storing. */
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

    /** The conversion in [segment], or neutral when the segment is absent, foreign or unreadable. */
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
