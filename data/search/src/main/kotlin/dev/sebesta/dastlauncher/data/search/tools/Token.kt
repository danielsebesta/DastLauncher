package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal

internal sealed interface Token {
    data class Number(val value: BigDecimal) : Token

    /** One of `+ - * / ^`, already normalised from the signs ×, ÷, −, ·. */
    data class Operator(val symbol: Char) : Token

    /** One of `<`, `<=`, `>`, `>=`, `==` and `!=`. */
    data class Comparison(val symbol: String) : Token

    data class Function(val name: String) : Token

    data class Constant(val name: String) : Token

    data class BooleanLiteral(val value: Boolean) : Token

    data object And : Token

    data object Or : Token

    /** The word `not`. The sign `!` is [Exclamation], which the parser reads as factorial or negation by position. */
    data object Not : Token

    /** Separates a function's arguments: `,` or `;`, depending on the locale's decimal separator (rule 48). */
    data object ArgumentSeparator : Token

    data object Open : Token

    data object Close : Token

    data object Exclamation : Token

    data object Percent : Token
}
