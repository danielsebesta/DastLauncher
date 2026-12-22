package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface ChangelogBlock {
    data class Heading(val text: String) : ChangelogBlock

    data class Item(val spans: List<ChangelogSpan>) : ChangelogBlock

    data class Paragraph(val spans: List<ChangelogSpan>) : ChangelogBlock
}
