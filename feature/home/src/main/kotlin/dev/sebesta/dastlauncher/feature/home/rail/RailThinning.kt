package dev.sebesta.dastlauncher.feature.home.rail

/**
 * Which letters give way to a dot when the slots are too short for every glyph (pitch under the thinning pitch):
 * every second letter, and any letter beside an end glyph such as the star or the gear. The end glyphs are always
 * drawn, so a letter next to one would otherwise touch it; in landscape the "Y" overlapped the gear (night lane,
 * bug 5).
 */
internal object RailThinning {
    fun isThinned(entries: List<RailEntry>, index: Int, pitch: Float, thinPitch: Float): Boolean {
        if (pitch >= thinPitch || entries[index].kind != RailEntryKind.Section) return false
        return index % 2 == 1 || isEndGlyph(entries.getOrNull(index - 1)) || isEndGlyph(entries.getOrNull(index + 1))
    }

    private fun isEndGlyph(entry: RailEntry?): Boolean = entry != null && entry.kind != RailEntryKind.Section
}
