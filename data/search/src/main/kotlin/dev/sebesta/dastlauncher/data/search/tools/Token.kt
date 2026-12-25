package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal

internal sealed interface Token {
    data class Number(val value: BigDecimal, val hasBasePrefix: Boolean = false) : Token

    data class Operator(val symbol: Char) : Token

    data class Bitwise(val operation: BitwiseOperation) : Token

    data class Comparison(val symbol: String) : Token

    data class Function(val name: String) : Token

    data class Constant(val name: String) : Token

    data class BooleanLiteral(val value: Boolean) : Token

    data object And : Token

    data object Or : Token

    data object Not : Token

    data object ArgumentSeparator : Token

    data object Open : Token

    data object Close : Token

    data object Exclamation : Token

    data object Percent : Token

    data object Of : Token

    data object Complement : Token
}
