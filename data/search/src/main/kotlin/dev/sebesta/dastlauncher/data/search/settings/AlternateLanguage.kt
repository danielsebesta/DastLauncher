package dev.sebesta.dastlauncher.data.search.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import java.util.Locale

/** The language search reads the other supported language's name in, whichever one the device is set to. */
internal fun Context.alternateLanguage(): Locale =
    if (resources.configuration.locales[0].language == CZECH_LANGUAGE) {
        Locale.ENGLISH
    } else {
        Locale.forLanguageTag(CZECH_LANGUAGE)
    }

// The configuration copy only reads the bundled other-language string; it never becomes the app locale.
// Primary distribution is the GitHub/F-Droid APK (docs/PLAN.md), not a locale-split Play bundle, so no
// Play Core language pack is involved.
@SuppressLint("AppBundleLocaleChanges")
internal fun Context.stringIn(locale: Locale, @StringRes resource: Int): String {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration).getString(resource)
}

internal const val CZECH_LANGUAGE = "cs"
