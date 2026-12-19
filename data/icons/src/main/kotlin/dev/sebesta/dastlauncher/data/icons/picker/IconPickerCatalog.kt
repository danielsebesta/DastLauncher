package dev.sebesta.dastlauncher.data.icons.picker

import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog

/**
 * Builds the picker's item lists from each source. Builders only make descriptors: no glyph is rendered,
 * no pack drawable is loaded and no image file is opened here, so a tab can be built (and searched)
 * before a single preview exists. The grid loads previews for visible cells only.
 */
object IconPickerCatalog {
    /**
     * The Material Symbols tab. [labelOf] resolves a symbol's localised label (the UI reads
     * [MaterialSymbolCatalog.Entry.labelRes]); [localisedSynonymsOf] adds the localised synonym words
     * from resources beside the keyword table. Order is the catalogue's own, grouped by meaning, which
     * is also the empty-query grid order.
     */
    fun symbols(
        labelOf: (MaterialSymbolCatalog.Entry) -> String,
        localisedSynonymsOf: (MaterialSymbolCatalog.Entry) -> List<String> = { emptyList() },
    ): List<IconPickerItem.Symbol> = MaterialSymbolCatalog.all().map { entry ->
        IconPickerItem.Symbol(
            symbolName = entry.name,
            label = labelOf(entry),
            searchTerms = listOf(entry.name.replace('_', ' ')) +
                MaterialSymbolSynonyms.synonymsOf(entry.name) +
                localisedSynonymsOf(entry),
        )
    }

    /**
     * One pack's tab from its drawable names, in the pack's own order (the order its drawable list
     * declares). The label is the drawable name made readable; the raw name parts stay searchable, so
     * `com_whatsapp` is found by "whatsapp" and read by TalkBack as "com whatsapp" until a pack gives
     * real names, which packs do not.
     */
    fun packDrawables(
        packPackage: String,
        themed: Boolean,
        drawableNames: List<String>,
    ): List<IconPickerItem.PackDrawable> = drawableNames.map { name ->
        IconPickerItem.PackDrawable(
            packPackage = packPackage,
            drawableName = name,
            themed = themed,
            label = humanizeDrawableName(name),
            searchTerms = listOf(name.replace('_', ' '), name.replace("_", "")),
        )
    }

    /**
     * The custom-images tab from the picked-image store's contents: stored file name to the label the
     * person saw when picking. Newest first is the caller's order; this keeps it.
     */
    fun customImages(images: List<Pair<String, String>>): List<IconPickerItem.CustomImage> =
        images.map { (storedName, label) ->
            IconPickerItem.CustomImage(
                storedName = storedName,
                label = label,
                searchTerms = listOf(storedName.substringBeforeLast('.').replace('_', ' ')),
            )
        }

    /** `com_whatsapp` reads as "Com whatsapp"; a name with no letters stays as it is. */
    internal fun humanizeDrawableName(name: String): String {
        val words = name.split('_', '-', '.').filter { it.isNotEmpty() }
        if (words.isEmpty()) return name
        return words.joinToString(" ").replaceFirstChar { it.uppercase() }
    }
}
