package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.data.search.tools.DateOffsetResult
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneDifferenceResult
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import java.text.DateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import kotlin.math.abs

private const val MINUTES_PER_HOUR = 60
private const val PREVIEW_DAYS = 30L
private const val PREVIEW_HOURS = 8
private const val PREVIEW_MINUTES = PREVIEW_HOURS * MINUTES_PER_HOUR

/**
 * The locale-free text a time-zone difference copies as: a signed `h:mm`, such as `+8:00` or `-3:30`.
 * Shared with the opener so tapping the row and pressing Enter copy the same thing.
 */
internal fun timeZoneDifferenceCopyText(minutes: Int): String {
    if (minutes == 0) return "0:00"
    val sign = if (minutes < 0) "-" else "+"
    val total = abs(minutes)
    val remainder = total % MINUTES_PER_HOUR
    return "$sign${total / MINUTES_PER_HOUR}:${remainder.toString().padStart(2, '0')}"
}

/**
 * The answer to a date question, with the question echoed above it. Tapping copies the ISO date;
 * long-pressing copies the shown date with its distance from today.
 */
@Composable
internal fun DateOffsetResultRow(
    row: SearchRow.DateOffset,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = row.result
    val shownDate = remember(result.date) { formatDate(result.date) }
    val phrase = dateOffsetPhrase(result.dayOffset)
    val value = stringResource(R.string.search_date_offset_value, shownDate, phrase)
    val answer = stringResource(R.string.search_date_offset_result, value)
    val description = stringResource(R.string.search_date_offset_description, result.echo, value)
    val copyDate = stringResource(R.string.search_action_copy_number, result.date.toString())
    ToolListItem(
        headline = answer,
        overline = result.echo,
        highlighted = highlighted,
        modifier = modifier
            .semantics { contentDescription = description }
            .combinedClickable(
                onClickLabel = copyDate,
                onClick = { onCopy(result.date.toString()) },
                onLongClick = { onCopy(value) },
            ),
    )
}

@Composable
private fun dateOffsetPhrase(dayOffset: Long): String = when {
    dayOffset > 0 -> pluralStringResource(
        R.plurals.search_date_offset_days_ahead,
        dayOffset.toInt(),
        dayOffset,
    )

    dayOffset < 0 -> {
        val days = -dayOffset
        pluralStringResource(R.plurals.search_date_offset_days_ago, days.toInt(), days)
    }

    else -> stringResource(R.string.search_date_offset_today)
}

private fun formatDate(date: LocalDate): String {
    val instant = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
    return DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date.from(instant))
}

/**
 * How far apart two zones are right now. Tapping copies a signed `h:mm`; long-pressing copies the
 * shown hours and minutes.
 */
@Composable
internal fun TimeZoneDifferenceResultRow(
    row: SearchRow.TimeZoneDifference,
    highlighted: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = row.result
    val value = timeZoneDifferenceValue(result.minutes)
    val answer = stringResource(R.string.search_timezone_difference_result, value)
    val description = stringResource(R.string.search_timezone_difference_description, result.echo, value)
    val copyValue = stringResource(R.string.search_action_copy_number, timeZoneDifferenceCopyText(result.minutes))
    ToolListItem(
        headline = answer,
        overline = result.echo,
        highlighted = highlighted,
        modifier = modifier
            .semantics { contentDescription = description }
            .combinedClickable(
                onClickLabel = copyValue,
                onClick = { onCopy(timeZoneDifferenceCopyText(result.minutes)) },
                onLongClick = { onCopy(value) },
            ),
    )
}

@Composable
private fun timeZoneDifferenceValue(minutes: Int): String {
    val total = abs(minutes)
    val hours = total / MINUTES_PER_HOUR
    val remainder = total % MINUTES_PER_HOUR
    val parts = buildList {
        if (hours > 0) add(pluralStringResource(R.plurals.search_timezone_difference_hours, hours, hours))
        if (remainder > 0) {
            add(pluralStringResource(R.plurals.search_timezone_difference_minutes, remainder, remainder))
        }
        if (isEmpty()) add(pluralStringResource(R.plurals.search_timezone_difference_minutes, 0, 0))
    }
    val sign = when {
        minutes < 0 -> "\u2212"
        minutes > 0 -> "+"
        else -> ""
    }
    return sign + parts.joinToString(" ")
}

@Preview(widthDp = 360)
@Composable
private fun DateOffsetResultRowPreview() {
    SearchPreviewTheme {
        DateOffsetResultRow(
            row = SearchRow.DateOffset(
                DateOffsetResult("in 30 days", LocalDate.parse("2026-12-24"), PREVIEW_DAYS),
            ),
            highlighted = true,
            onCopy = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun TimeZoneDifferenceResultRowPreview() {
    SearchPreviewTheme {
        TimeZoneDifferenceResultRow(
            row = SearchRow.TimeZoneDifference(
                TimeZoneDifferenceResult("time difference Prague Tokyo", PREVIEW_MINUTES),
            ),
            highlighted = false,
            onCopy = {},
        )
    }
}
