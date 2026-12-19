package dev.sebesta.dastlauncher.data.search.tools

internal class UnitDef(
    val symbol: String,
    val dimension: Dimension,
    val system: MeasurementSystem,
    val listed: Boolean,
    val names: List<String>,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double,
)
