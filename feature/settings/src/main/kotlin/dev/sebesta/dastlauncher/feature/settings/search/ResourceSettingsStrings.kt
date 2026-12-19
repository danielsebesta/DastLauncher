package dev.sebesta.dastlauncher.feature.settings.search

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

internal class ResourceSettingsStrings @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SettingsStrings {
    private val english: Context by lazy { context.inLocale(Locale.ENGLISH) }

    override fun texts(id: Int): List<String> = listOf(context.getString(id), english.getString(id)).distinct()
}

@SuppressLint("AppBundleLocaleChanges")
private fun Context.inLocale(locale: Locale): Context {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration)
}
