package dev.sebesta.dastlauncher.data.search.tools

internal enum class BitwiseOperation(val binding: Int) {
    Or(binding = 32),
    Xor(binding = 34),
    And(binding = 36),
    ShiftLeft(binding = 38),
    ShiftRight(binding = 38),
}
