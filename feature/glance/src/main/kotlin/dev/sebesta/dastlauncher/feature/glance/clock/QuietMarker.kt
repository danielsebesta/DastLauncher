package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em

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
