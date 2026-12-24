package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneResult
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

@Composable
internal fun TimeZoneResultRow(
    row: SearchRow.TimeZone,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = row.result
    val offset = dayOffsetLabel(result.dayOffset)
    val value = if (offset == null) {
        result.time
    } else {
        stringResource(R.string.search_timezone_value, result.time, offset)
    }
    val line = ToolLine(
        text = stringResource(R.string.search_timezone_result, value),
        description = stringResource(R.string.search_timezone_description, result.echo, value),
        copied = result.time,
        copiedInFull = value,
    )
    ToolCard(result.echo, listOf(line), highlighted, onCopy, modifier)
}

@Composable
private fun dayOffsetLabel(offset: Int): String? = when {
    offset > 0 -> pluralStringResource(R.plurals.search_timezone_days_ahead, offset, offset)

    offset < 0 -> {
        val days = -offset
        pluralStringResource(R.plurals.search_timezone_days_behind, days, days)
    }

    else -> null
}

@Preview(widthDp = 360)
@Composable
private fun TimeZoneResultRowPreview() {
    SearchPreviewTheme {
        TimeZoneResultRow(
            row = SearchRow.TimeZone(TimeZoneResult("15:00 Tokyo", "07:00", 1)),
            highlighted = true,
            onCopy = {},
        )
    }
}
