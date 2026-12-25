package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal

internal sealed interface Node {
    data class Number(val value: BigDecimal) : Node

    data class Constant(val name: String) : Node

    data class BooleanLiteral(val value: Boolean) : Node

    data class Negate(val operand: Node) : Node

    data class Not(val operand: Node) : Node

    data class Binary(val symbol: Char, val left: Node, val right: Node) : Node

    data class Bitwise(val operation: BitwiseOperation, val left: Node, val right: Node) : Node

    data class Complement(val operand: Node) : Node

    data class Comparison(val symbol: String, val left: Node, val right: Node) : Node

    data class And(val left: Node, val right: Node) : Node

    data class Or(val left: Node, val right: Node) : Node

    data class Factorial(val operand: Node) : Node

    data class Percent(val operand: Node) : Node

    data class Call(val function: String, val arguments: List<Node>) : Node
}
