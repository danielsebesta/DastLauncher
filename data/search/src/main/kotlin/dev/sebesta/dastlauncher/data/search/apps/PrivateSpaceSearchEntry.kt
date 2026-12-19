package dev.sebesta.dastlauncher.data.search.apps

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.search.R
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.ProfileKind
import java.util.Locale

object PrivateSpaceSearchEntry {
    const val ID_UNLOCK = "private-space-unlock"
    const val ID_SETUP = "private-space-setup"

    fun isSynthetic(id: String): Boolean = id == ID_UNLOCK || id == ID_SETUP

    fun entry(id: String, title: String, alternateTitle: String): SearchEntry = SearchEntry(
        source = SearchSource.Apps,
        id = id,
        title = title,
        fields = listOf(SearchField(alternateTitle, FieldRole.Shown)),
        usageKey = null,
        profile = ProfileKind.Private,
    )
}

fun AppIndex.privateSpaceSearchEntry(title: String, alternateTitle: String): SearchEntry? =
    privateSpaceSearchEntryId()?.let { PrivateSpaceSearchEntry.entry(it, title, alternateTitle) }

fun AppIndex.privateSpaceSearchEntryId(): String? = when {
    privateSpace?.isLocked == false -> null
    privateSpace != null -> PrivateSpaceSearchEntry.ID_UNLOCK
    isPrivateSpaceEntryAvailable -> PrivateSpaceSearchEntry.ID_SETUP
    else -> null
}

internal fun AppIndex.privateSpaceSearchEntry(context: Context): SearchEntry? {
    val title = context.getString(R.string.search_private_space_title)
    val alternateLocale = if (context.resources.configuration.locales[0].language == CZECH_LANGUAGE) {
        Locale.ENGLISH
    } else {
        Locale.forLanguageTag(CZECH_LANGUAGE)
    }
    val alternate = context.stringIn(alternateLocale, R.string.search_private_space_title)
    return privateSpaceSearchEntry(title, alternate)
}

@SuppressLint("AppBundleLocaleChanges")
private fun Context.stringIn(locale: Locale, @StringRes resource: Int): String {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration).getString(resource)
}

private const val CZECH_LANGUAGE = "cs"
