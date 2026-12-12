package dev.sebesta.dastlauncher.data.search.tools

/** Why a complete expression has no result (rule 50). */
enum class CalculationError {
    DivisionByZero,
    TooLarge,
    OutsideDomain,
    InvalidArguments,
}
