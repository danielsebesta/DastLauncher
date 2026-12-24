package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.data.search.tools.BaseLine
import dev.sebesta.dastlauncher.data.search.tools.CalculationError
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.data.search.tools.NumberBase
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

@Composable
internal fun CalculationResultRow(
    row: SearchRow.Calculation,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = row.result
    val lines = when (result) {
        is CalculatorResult.Value -> listOf(answerLine(result.expression, result.text))

        is CalculatorResult.BooleanValue -> listOf(
            answerLine(
                result.expression,
                stringResource(if (result.value) R.string.search_boolean_true else R.string.search_boolean_false),
            ),
        )

        is CalculatorResult.Bases -> result.lines.map { baseLine(result.expression, it) }

        is CalculatorResult.Failure -> {
            val reason = stringResource(result.error.messageRes())
            val spoken = stringResource(R.string.search_calculation_description, result.expression, reason)
            listOf(ToolLine(text = reason, description = spoken, copied = null))
        }
    }
    ToolCard(result.expression, lines, highlighted, onCopy, modifier)
}

@Composable
private fun answerLine(expression: String, answer: String) = ToolLine(
    text = stringResource(R.string.search_calculation_result, answer),
    description = stringResource(R.string.search_calculation_description, expression, answer),
    copied = answer,
)

@Composable
internal fun ConversionResultRow(
    row: SearchRow.Conversion,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val quantity = row.result.quantity
    val lines = row.result.lines.map { line ->
        ToolLine(
            text = stringResource(R.string.search_conversion_result, line.text),
            description = stringResource(R.string.search_conversion_description, quantity, line.text),
            copied = line.number,
            copiedInFull = line.text,
        )
    }
    ToolCard(quantity, lines, highlighted, onCopy, modifier)
}

private fun CalculationError.messageRes(): Int = when (this) {
    CalculationError.DivisionByZero -> R.string.search_error_division_by_zero
    CalculationError.TooLarge -> R.string.search_error_too_large
    CalculationError.OutsideDomain -> R.string.search_error_outside_domain
    CalculationError.InvalidArguments -> R.string.search_error_invalid_arguments
}

@Preview(widthDp = 360)
@Composable
private fun CalculationResultRowPreview() {
    SearchPreviewTheme {
        CalculationResultRow(
            row = SearchRow.Calculation(CalculatorResult.Value("200 + 15%", "230")),
            highlighted = true,
            onCopy = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun BooleanResultRowPreview() {
    SearchPreviewTheme {
        CalculationResultRow(
            row = SearchRow.Calculation(CalculatorResult.BooleanValue("1 < 2", true)),
            highlighted = true,
            onCopy = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun CalculationErrorRowPreview() {
    SearchPreviewTheme {
        CalculationResultRow(
            row = SearchRow.Calculation(CalculatorResult.Failure("5/0", CalculationError.DivisionByZero)),
            highlighted = false,
            onCopy = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun BasesResultRowPreview() {
    SearchPreviewTheme {
        CalculationResultRow(
            row = SearchRow.Calculation(
                CalculatorResult.Bases(
                    "0xFF",
                    listOf(
                        BaseLine(NumberBase.Decimal.radix, "255"),
                        BaseLine(NumberBase.Hexadecimal.radix, "FF"),
                        BaseLine(NumberBase.Binary.radix, "11111111"),
                    ),
                ),
            ),
            highlighted = true,
            onCopy = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun ConversionResultRowPreview() {
    SearchPreviewTheme {
        ConversionResultRow(
            row = SearchRow.Conversion(
                ConversionResult("20 °C", listOf(ConversionLine("68", "°F"), ConversionLine("293.15", "K"))),
            ),
            highlighted = false,
            onCopy = {},
        )
    }
}
