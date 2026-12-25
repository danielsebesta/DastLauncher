package dev.sebesta.dastlauncher.data.search.tools

data class BaseLine(val radix: Int, val digits: String) {
    val base: NumberBase? get() = NumberBase.ofRadix(radix)

    val prefixed: String get() = base?.prefix.orEmpty() + digits
}
