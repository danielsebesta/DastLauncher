package dev.sebesta.dastlauncher.feature.settings.search

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

/** Reads the bundled strings. English is the default resources, so it is in every install. */
internal class ResourceSettingsStrings @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SettingsStrings {
    private val english: Context by lazy { context.inLocale(Locale.ENGLISH) }

    override fun texts(id: Int): List<String> = listOf(context.getString(id), english.getString(id)).distinct()
}

// The configuration copy only reads the bundled English string; it never becomes the app locale. Distribution is the
// APK, not a locale-split Play bundle, so no language pack is involved.
@SuppressLint("AppBundleLocaleChanges")
private fun Context.inLocale(locale: Locale): Context {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration)
}
