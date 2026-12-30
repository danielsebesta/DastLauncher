package dev.sebesta.dastlauncher.feature.glance

enum class GlanceClockStyle(
    val id: String,
    internal val stacked: Boolean = false,
    internal val drawn: Boolean = false,
) {
    Default("default"),
    DotMatrix("dot_matrix", drawn = true),
    Segments("segments", drawn = true),
    Stripes("stripes"),
    Rings("rings", stacked = true, drawn = true),
    BoldTwoLine("bold_two_line", stacked = true),
    TonalTwoLine("tonal_two_line", stacked = true),
    WeightContrast("weight_contrast"),
    SpacedThin("spaced_thin"),
    Divider("divider"),
    Compact("compact"),
    ;

    companion object {
        fun fromId(id: String?): GlanceClockStyle = entries.firstOrNull { it.id == id } ?: Default

        internal fun fromStored(value: String?): GlanceClockStyle =
            entries.firstOrNull { it.id == value || it.name == value } ?: Default
    }
}
