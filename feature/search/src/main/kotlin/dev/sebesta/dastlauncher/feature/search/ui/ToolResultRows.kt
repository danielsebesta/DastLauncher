package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.data.search.tools.CalculationError
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/** The calculator's answer. Tapping a value copies it; an error has nothing to copy (rule 50). */
@Composable
internal fun CalculationResultRow(
    row: SearchRow.Calculation,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = row.result
    val answer = when (result) {
        is CalculatorResult.Value -> stringResource(R.string.search_calculation_result, result.text)
        is CalculatorResult.Failure -> stringResource(result.error.messageRes())
    }
    val description = stringResource(R.string.search_calculation_description, result.expression, answer)
    ToolListItem(
        headline = answer,
        overline = result.expression,
        highlighted = highlighted,
        modifier = modifier
            .semantics { contentDescription = description }
            .copyable(result as? CalculatorResult.Value, onCopy),
    )
}

private fun Modifier.copyable(value: CalculatorResult.Value?, onCopy: (String) -> Unit): Modifier =
    if (value == null) this else combinedClickable(onClick = { onCopy(value.text) })

/** The unit converter's lines, with the input echoed above the first one. Tapping a line copies its number;
 *  long-pressing copies the number and its unit. */
@Composable
internal fun ConversionResultRow(
    row: SearchRow.Conversion,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        row.result.lines.forEachIndexed { index, line ->
            val answer = stringResource(R.string.search_conversion_result, line.text)
            val description = stringResource(R.string.search_conversion_description, row.result.quantity, answer)
            val copyNumber = stringResource(R.string.search_action_copy_number, line.number)
            ToolListItem(
                headline = answer,
                overline = row.result.quantity.takeIf { index == 0 },
                highlighted = highlighted && index == 0,
                modifier = Modifier
                    .semantics { contentDescription = description }
                    .combinedClickable(
                        onClickLabel = copyNumber,
                        onClick = { onCopy(line.number) },
                        onLongClick = { onCopy(line.text) },
                    ),
            )
        }
    }
}

@Composable
private fun ToolListItem(headline: String, overline: String?, highlighted: Boolean, modifier: Modifier = Modifier) {
    // Numbers and expressions read left to right in a right-to-left layout too (section 5).
    val numbers = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr)
    ListItem(
        modifier = modifier.fillMaxWidth().highlightedIf(highlighted),
        overlineContent = overline?.let { { Text(text = it, style = numbers) } },
        trailingContent = if (highlighted) ({ BestMatchMark() }) else null,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    ) {
        Text(text = headline, style = numbers)
    }
}

private fun CalculationError.messageRes(): Int = when (this) {
    CalculationError.DivisionByZero -> R.string.search_error_division_by_zero
    CalculationError.TooLarge -> R.string.search_error_too_large
    CalculationError.OutsideDomain -> R.string.search_error_outside_domain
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
