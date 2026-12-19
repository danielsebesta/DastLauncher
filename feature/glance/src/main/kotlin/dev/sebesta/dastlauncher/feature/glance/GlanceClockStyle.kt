package dev.sebesta.dastlauncher.feature.glance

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
        fun fromId(id: String?): GlanceClockStyle = entries.firstOrNull { it.id == id } ?: Default

        internal fun fromStored(value: String?): GlanceClockStyle =
            entries.firstOrNull { it.id == value || it.name == value } ?: Default
    }
}
