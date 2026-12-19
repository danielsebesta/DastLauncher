package dev.sebesta.dastlauncher.data.icons.picker

import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog

object IconPickerCatalog {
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

    fun customImages(images: List<Pair<String, String>>): List<IconPickerItem.CustomImage> =
        images.map { (storedName, label) ->
            IconPickerItem.CustomImage(
                storedName = storedName,
                label = label,
                searchTerms = listOf(storedName.substringBeforeLast('.').replace('_', ' ')),
            )
        }

    internal fun humanizeDrawableName(name: String): String {
        val words = name.split('_', '-', '.').filter { it.isNotEmpty() }
        if (words.isEmpty()) return name
        return words.joinToString(" ").replaceFirstChar { it.uppercase() }
    }
}
