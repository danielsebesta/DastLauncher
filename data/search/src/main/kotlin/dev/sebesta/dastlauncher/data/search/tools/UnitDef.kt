package dev.sebesta.dastlauncher.data.search.tools

/**
 * A unit of measurement. Values convert to and from the base unit of the dimension; temperature is not linear, so the
 * two directions are functions.
 *
 * @property listed whether the unit appears when the text names no target
 * @property names English and Czech names, singular and plural, besides the [symbol]
 */
internal class UnitDef(
    val symbol: String,
    val dimension: Dimension,
    val system: MeasurementSystem,
    val listed: Boolean,
    val names: List<String>,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double,
)
