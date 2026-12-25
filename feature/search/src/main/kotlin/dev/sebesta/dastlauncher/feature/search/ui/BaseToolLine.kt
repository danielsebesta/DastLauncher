package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.data.search.tools.BaseLine
import dev.sebesta.dastlauncher.data.search.tools.NumberBase
import dev.sebesta.dastlauncher.feature.search.R

private const val BITS_IN_GROUP = 4

@Composable
internal fun baseLine(expression: String, line: BaseLine): ToolLine {
    val base = when (line.base) {
        NumberBase.Decimal -> stringResource(R.string.search_base_decimal)
        NumberBase.Hexadecimal -> stringResource(R.string.search_base_hexadecimal)
        NumberBase.Binary -> stringResource(R.string.search_base_binary)
        NumberBase.Octal -> stringResource(R.string.search_base_octal)
        null -> stringResource(R.string.search_base_other, line.radix)
    }
    return ToolLine(
        text = if (line.base == NumberBase.Binary) line.digits.inGroupsOfBits() else line.digits,
        description = stringResource(R.string.search_calculation_description, expression, "$base ${line.digits}"),
        copied = line.digits,
        copiedInFull = line.prefixed.takeIf { it != line.digits },
        label = base,
    )
}

private fun String.inGroupsOfBits(): String = reversed().chunked(BITS_IN_GROUP).joinToString(" ").reversed()
