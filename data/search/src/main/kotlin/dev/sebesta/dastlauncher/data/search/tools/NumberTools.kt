package dev.sebesta.dastlauncher.data.search.tools

import android.content.Context
import dev.sebesta.dastlauncher.data.search.settings.LocaleKeyed
import java.util.Locale

/** The calculator and the unit converter for one language: both read and write numbers the way it does. */
internal class NumberTools(locale: Locale) {
    val calculator = Calculator(locale)
    val converter = UnitConverter(locale)
}

/**
 * The number tools for the app's current language: built for the first search, and again after the per-app language
 * changed, so a result never keeps the separators of the language the process started in.
 */
internal fun Context.currentNumberTools(): () -> NumberTools =
    LocaleKeyed(this) { NumberTools(it.resources.configuration.locales[0]) }::get
