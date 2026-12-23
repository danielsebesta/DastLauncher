package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocale
import java.text.NumberFormat

private const val PERCENT = 100.0

@Composable
internal fun percentText(percent: Int): String {
    val locale = LocalLocale.current.platformLocale
    return remember(percent, locale) { NumberFormat.getPercentInstance(locale).format(percent / PERCENT) }
}
