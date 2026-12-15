package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em

/**
 * The device's clock with everything outside the time drawn at half size: "7:08 PM" keeps the digits at the clock's
 * size and the marker small, before ("오후 8:50") or after the time. A full-size marker made a twelve-hour clock half
 * as wide again as the time it labels (polish audit, 2026-12-15). A clock with no digits is returned whole.
 */
internal fun quietMarker(clock: String): AnnotatedString {
    val first = clock.indexOfFirst(Character::isDigit)
    val last = clock.indexOfLast(Character::isDigit)
    if (first < 0) return AnnotatedString(clock)
    return buildAnnotatedString {
        withStyle(MarkerStyle) { append(clock.substring(0, first)) }
        append(clock.substring(first, last + 1))
        withStyle(MarkerStyle) { append(clock.substring(last + 1)) }
    }
}

private val MarkerStyle = SpanStyle(fontSize = 0.5.em)
