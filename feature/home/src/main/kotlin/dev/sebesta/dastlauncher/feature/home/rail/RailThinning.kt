package dev.sebesta.dastlauncher.feature.home.rail

internal object RailThinning {
    fun isThinned(entries: List<RailEntry>, index: Int, pitch: Float, thinPitch: Float): Boolean {
        if (pitch >= thinPitch || entries[index].kind != RailEntryKind.Section) return false
        return index % 2 == 1 || isEndGlyph(entries.getOrNull(index - 1)) || isEndGlyph(entries.getOrNull(index + 1))
    }

    private fun isEndGlyph(entry: RailEntry?): Boolean = entry != null && entry.kind != RailEntryKind.Section
}
