package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacements
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerSearch

internal data class IconReplacementSection(
    val key: String,
    val packLabel: String?,
    val icons: List<IconPickerItem.PackDrawable>,
)

internal fun IconReplacements.sectionsFor(query: String): List<IconReplacementSection> {
    val everyPack = packs.map { pack ->
        val matches = IconPickerSearch.search(pack.icons, query).filterIsInstance<IconPickerItem.PackDrawable>()
        IconReplacementSection(key = pack.packageName, packLabel = pack.label, icons = matches)
    }
    val suggestions = IconReplacementSection(
        key = SUGGESTED_KEY,
        packLabel = null,
        icons = if (query.isBlank()) suggested else emptyList(),
    )
    return (listOf(suggestions) + everyPack).filter { it.icons.isNotEmpty() }
}

private const val SUGGESTED_KEY = "suggested"
