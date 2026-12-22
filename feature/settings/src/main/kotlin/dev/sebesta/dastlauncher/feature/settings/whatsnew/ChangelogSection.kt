package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.compose.runtime.Immutable

@Immutable
internal data class ChangelogSection(val title: String?, val entries: List<List<ChangelogSpan>>) {
    companion object {
        fun of(blocks: List<ChangelogBlock>): List<ChangelogSection> =
            blocks.fold(emptyList<ChangelogSection>()) { sections, block ->
                when (block) {
                    is ChangelogBlock.Heading -> sections + ChangelogSection(block.text, emptyList())
                    is ChangelogBlock.Item -> sections.withEntry(block.spans)
                    is ChangelogBlock.Paragraph -> sections.withEntry(block.spans)
                }
            }.filter { it.entries.isNotEmpty() }

        private fun List<ChangelogSection>.withEntry(spans: List<ChangelogSpan>): List<ChangelogSection> {
            val last = lastOrNull() ?: return listOf(ChangelogSection(null, listOf(spans)))
            return dropLast(1) + last.copy(entries = last.entries + listOf(spans))
        }
    }
}
