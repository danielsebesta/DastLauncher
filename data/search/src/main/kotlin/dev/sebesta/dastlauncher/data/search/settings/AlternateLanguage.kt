package dev.sebesta.dastlauncher.data.search.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import java.util.Locale

internal fun Context.alternateLanguage(): Locale =
    if (resources.configuration.locales[0].language == CZECH_LANGUAGE) {
        Locale.ENGLISH
    } else {
        Locale.forLanguageTag(CZECH_LANGUAGE)
    }

@SuppressLint("AppBundleLocaleChanges")
internal fun Context.stringIn(locale: Locale, @StringRes resource: Int): String {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration).getString(resource)
}

internal const val CZECH_LANGUAGE = "cs"
