package dev.sebesta.dastlauncher.data.search.tools

import android.content.Context
import dev.sebesta.dastlauncher.data.search.settings.LocaleKeyed
import java.util.Locale

internal class NumberTools(locale: Locale) {
    val calculator = Calculator(locale)
    val converter = UnitConverter(locale)
    val percentPhrase = PercentPhrase(locale)
}

internal fun Context.currentNumberTools(): () -> NumberTools =
    LocaleKeyed(this) { NumberTools(it.resources.configuration.locales[0]) }::get
