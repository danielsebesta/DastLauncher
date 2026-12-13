package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.resolve.normalizedMonogram
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog

/**
 * Encodes [PerAppIconChoice] values for DataStore. Version `2` adds bundled symbol and monogram rows.
 * Legacy rows without a version prefix are still read as v1 pack/platform/picked tokens (pre-release #145 clean store).
 */
internal object IconChoiceCodec {
    private const val VERSION = "2"
    private const val SEP = "|"
    private const val KIND = 1
    private const val A = 2
    private const val B = 3
    private const val C = 4
    private const val D = 5
    private const val V1_PACK_FIELDS = 4

    fun encode(choice: PerAppIconChoice): String? = when (choice) {
        PerAppIconChoice.Automatic -> null

        PerAppIconChoice.AppIcon -> "$VERSION${SEP}platform"

        is PerAppIconChoice.PackDrawable -> listOf(
            VERSION,
            "pack",
            choice.packPackage,
            choice.drawableName,
            if (choice.loads) "1" else "0",
            if (choice.themed) "1" else "0",
        ).joinToString(SEP)

        is PerAppIconChoice.PickedImage -> "$VERSION${SEP}picked${SEP}${if (choice.loads) "1" else "0"}"

        is PerAppIconChoice.BundledSymbol -> {
            if (!MaterialSymbolCatalog.contains(choice.symbolName)) return null
            "$VERSION${SEP}sym${SEP}${choice.symbolName}${SEP}${choice.tintRole.encoded()}"
        }

        is PerAppIconChoice.Monogram -> {
            val text = choice.text.normalizedMonogram() ?: return null
            "$VERSION${SEP}mono${SEP}$text${SEP}${choice.tintRole.encoded()}"
        }
    }

    fun decode(raw: String): PerAppIconChoice? {
        val tokens = raw.split(SEP)
        return if (tokens.firstOrNull() == VERSION) decodeV2(tokens) else decodeV1(tokens)
    }

    private fun decodeV2(tokens: List<String>): PerAppIconChoice? = when (tokens.getOrNull(KIND)) {
        "platform" -> PerAppIconChoice.AppIcon

        "pack" -> {
            val pack = tokens.getOrNull(A) ?: return null
            val drawable = tokens.getOrNull(B) ?: return null
            PerAppIconChoice.PackDrawable(
                packPackage = pack,
                drawableName = drawable,
                loads = tokens.getOrNull(C) == "1",
                themed = tokens.getOrNull(D) == "1",
            )
        }

        "picked" -> PerAppIconChoice.PickedImage(loads = tokens.getOrNull(A) == "1")

        "sym" -> {
            val name = tokens.getOrNull(A) ?: return null
            if (!MaterialSymbolCatalog.contains(name)) return null
            PerAppIconChoice.BundledSymbol(name, tokens.getOrNull(B).tintRole())
        }

        "mono" -> {
            val text = tokens.getOrNull(A)?.normalizedMonogram() ?: return null
            PerAppIconChoice.Monogram(text, tokens.getOrNull(B).tintRole())
        }

        else -> null
    }

    /** v1 rows: `platform`, `picked:1`, `pack:pkg:name:loads[:themed]` */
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
