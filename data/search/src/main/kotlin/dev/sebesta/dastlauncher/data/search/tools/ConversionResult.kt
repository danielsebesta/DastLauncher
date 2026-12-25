package dev.sebesta.dastlauncher.data.search.tools

data class ConversionLine(val number: String, val unit: String) {
    val text: String get() = "$number $unit"
}

data class ConversionResult(
    val quantity: String,
    val lines: List<ConversionLine>,
    val hasTarget: Boolean = false,
)
