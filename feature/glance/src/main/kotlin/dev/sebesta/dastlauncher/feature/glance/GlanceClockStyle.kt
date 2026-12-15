package dev.sebesta.dastlauncher.feature.glance

/**
 * Available typographic treatments for the glance time.
 *
 * Each style has a stable [id]: the string it is stored and backed up under, which never changes once released. An id
 * this version does not know, such as one from a newer backup, reads as [Default].
 *
 * @property stacked true when the style is taller than one line, so the battery slot moves beside the date to keep
 *   the header short.
 */
enum class GlanceClockStyle(val id: String, internal val stacked: Boolean = false) {
    Default("default"),
    BoldTwoLine("bold_two_line", stacked = true),
    OutlineTwoLine("outline_two_line", stacked = true),
    TonalTwoLine("tonal_two_line", stacked = true),
    WeightContrast("weight_contrast"),
    SpacedThin("spaced_thin"),
    DigitGrid("digit_grid", stacked = true),
    VerticalColumn("vertical_column", stacked = true),
    SpelledOut("spelled_out", stacked = true),
    Pill("pill"),
    SideMinutes("side_minutes"),
    Divider("divider"),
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
