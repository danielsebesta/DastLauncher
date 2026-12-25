package dev.sebesta.dastlauncher.data.search.tools

internal class InfixOperator(
    val symbol: String,
    val leftBinding: Int,
    val rightBinding: Int,
    val implicit: Boolean = false,
    val bitwise: BitwiseOperation? = null,
) {
    fun combine(left: Node, right: Node): Node = when {
        bitwise != null -> Node.Bitwise(bitwise, left, right)
        symbol == OR -> Node.Or(left, right)
        symbol == AND -> Node.And(left, right)
        leftBinding == OperatorTable.COMPARISON_BINDING -> Node.Comparison(symbol, left, right)
        else -> Node.Binary(symbol.first(), left, right)
    }

    companion object {
        const val OR = "or"
        const val AND = "and"
    }
}
