package dev.sebesta.dastlauncher.data.search.tools

import java.util.Locale

/** Which units a locale reads first. Neutral units, such as time and data, belong to both. */
enum class MeasurementSystem {
    Metric,
    UsCustomary,
    Neutral,
    ;

    companion object {
        private val usCustomaryCountries = setOf("US", "LR", "MM")

        fun of(locale: Locale): MeasurementSystem =
            if (locale.country in usCustomaryCountries) UsCustomary else Metric
    }
}
