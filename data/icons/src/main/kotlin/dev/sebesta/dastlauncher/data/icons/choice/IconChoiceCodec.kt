package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.data.icons.conversion.IconConversionCodec
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.resolve.normalizedMonogram
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog

@Suppress("CyclomaticComplexMethod", "ReturnCount")
internal object IconChoiceCodec {
    private const val VERSION = "2"
    private const val VERSION_WITH_CONVERSION = "3"
    private const val SEP = "|"
    private const val KIND = 1
    private const val A = 2
    private const val B = 3
    private const val C = 4
    private const val D = 5
    private const val V1_PACK_FIELDS = 4

    fun encode(choice: PerAppIconChoice): String? {
        val row = when (choice) {
            PerAppIconChoice.Automatic -> return null

            PerAppIconChoice.AppIcon -> "$VERSION${SEP}platform"

            is PerAppIconChoice.ConvertedAppIcon -> {
                if (choice.conversion.isNeutral) return null
                "$VERSION_WITH_CONVERSION${SEP}converted"
            }

            is PerAppIconChoice.PackDrawable -> listOf(
                VERSION,
                "pack",
                choice.packPackage,
                choice.drawableName,
                if (choice.loads) "1" else "0",
                if (choice.themed) "1" else "0",
            ).joinToString(SEP)

            is PerAppIconChoice.PickedImage ->
                "$VERSION${SEP}picked${SEP}${if (choice.loads) "1" else "0"}"

            is PerAppIconChoice.BundledSymbol -> {
                if (!MaterialSymbolCatalog.contains(choice.symbolName)) return null
                "$VERSION${SEP}sym${SEP}${choice.symbolName}${SEP}${choice.tintRole.encoded()}"
            }

            is PerAppIconChoice.Monogram -> {
                val text = choice.text.normalizedMonogram() ?: return null
                "$VERSION${SEP}mono${SEP}$text${SEP}${choice.tintRole.encoded()}"
            }
        }
        val segment = IconConversionCodec.encodeSegment(choice.conversion) ?: return row
        val versioned = if (row.startsWith(VERSION_WITH_CONVERSION)) {
            row
        } else {
            VERSION_WITH_CONVERSION + row.removePrefix(VERSION)
        }
        return versioned + SEP + segment
    }

    fun decode(raw: String): PerAppIconChoice? {
        val tokens = raw.split(SEP)
        return if (tokens.firstOrNull() == VERSION || tokens.firstOrNull() == VERSION_WITH_CONVERSION) {
            decodeV2(tokens)
        } else {
            decodeV1(tokens)
        }
    }

    private fun decodeV2(tokens: List<String>): PerAppIconChoice? {
        val conversion = IconConversionCodec.decodeSegment(tokens.lastOrNull())
        return when (tokens.getOrNull(KIND)) {
            "platform" -> if (conversion.isNeutral) {
                PerAppIconChoice.AppIcon
            } else {
                PerAppIconChoice.ConvertedAppIcon(conversion)
            }

            "converted" -> if (conversion.isNeutral) null else PerAppIconChoice.ConvertedAppIcon(conversion)

            "pack" -> {
                val pack = tokens.getOrNull(A) ?: return null
                val drawable = tokens.getOrNull(B) ?: return null
                PerAppIconChoice.PackDrawable(
                    packPackage = pack,
                    drawableName = drawable,
                    loads = tokens.getOrNull(C) == "1",
                    themed = tokens.getOrNull(D) == "1",
                    conversion = conversion,
                )
            }

            "picked" -> PerAppIconChoice.PickedImage(
                loads = tokens.getOrNull(A) == "1",
                conversion = conversion,
            )

            "sym" -> {
                val name = tokens.getOrNull(A) ?: return null
                if (!MaterialSymbolCatalog.contains(name)) return null
                PerAppIconChoice.BundledSymbol(name, tokens.getOrNull(B).tintRole(), conversion)
            }

            "mono" -> {
                val text = tokens.getOrNull(A)?.normalizedMonogram() ?: return null
                PerAppIconChoice.Monogram(text, tokens.getOrNull(B).tintRole(), conversion)
            }

            else -> null
        }
    }

    private fun decodeV1(tokens: List<String>): PerAppIconChoice? = when {
        tokens.size == 1 && tokens[0] == "platform" -> PerAppIconChoice.AppIcon

        tokens.size == 2 && tokens[0] == "picked" -> PerAppIconChoice.PickedImage(loads = tokens[1] == "1")

        tokens.size >= V1_PACK_FIELDS && tokens[0] == "pack" ->
            PerAppIconChoice.PackDrawable(
                packPackage = tokens[1],
                drawableName = tokens[2],
                loads = tokens[3] == "1",
                themed = tokens.getOrNull(C) == "1",
            )

        else -> null
    }

    private fun IconGlyphTintRole.encoded(): String = when (this) {
        IconGlyphTintRole.Primary -> "P"
        IconGlyphTintRole.Secondary -> "S"
        IconGlyphTintRole.Tertiary -> "T"
        IconGlyphTintRole.Neutral -> "N"
    }

    private fun String?.tintRole(): IconGlyphTintRole = when (this) {
        "S" -> IconGlyphTintRole.Secondary
        "T" -> IconGlyphTintRole.Tertiary
        "N" -> IconGlyphTintRole.Neutral
        else -> IconGlyphTintRole.Primary
    }
}
