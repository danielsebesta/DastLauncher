package dev.sebesta.dastlauncher.feature.glance

/**
 * Available typographic treatments for the glance time.
 *
 * Each style has a stable [id]: the string it is stored and backed up under, which never changes once released. An id
 * this version does not know reads as [Default]: one from a newer backup, and one of the styles retired in the move to
 * eight (`outline_two_line`, `digit_grid`, `vertical_column`, `pill`, `side_minutes`). A retired id is never reused;
 * the dot matrix that joined later is `dot_matrix`, not the retired grid under a new face.
 *
 * @property stacked true when the style is taller than one line, so the battery slot moves beside the date to keep
 *   the header short.
 */
enum class GlanceClockStyle(val id: String, internal val stacked: Boolean = false) {
    Default("default"),
    Compact("compact"),
    BoldTwoLine("bold_two_line", stacked = true),
    TonalTwoLine("tonal_two_line", stacked = true),
    WeightContrast("weight_contrast"),
    SpacedThin("spaced_thin"),
    SpelledOut("spelled_out", stacked = true),
    Divider("divider"),
    DotMatrix("dot_matrix"),
    ;

    companion object {
        /** The style named [id], or [Default] when [id] is missing or unknown. */
        fun fromId(id: String?): GlanceClockStyle = entries.firstOrNull { it.id == id } ?: Default

        /**
         * The style kept in the preferences file. Files written before ids existed hold the enum's own name, so a
         * name is read too.
         */
        internal fun fromStored(value: String?): GlanceClockStyle =
            entries.firstOrNull { it.id == value || it.name == value } ?: Default
    }
}
