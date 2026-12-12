package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal

internal sealed interface Token {
    data class Number(val value: BigDecimal) : Token

    /** One of `+ - * / ^`, already normalised from the signs ×, ÷, −, ·. */
    data class Operator(val symbol: Char) : Token

    data class Function(val name: String) : Token

    data class Constant(val name: String) : Token

    data object Open : Token

    data object Close : Token

    data object Factorial : Token

    data object Percent : Token
}
