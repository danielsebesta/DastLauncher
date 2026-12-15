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

/**
 * The synthetic "Private space" search result (app index rule 55). It carries no private app, label or icon: while
 * the space is locked the entry only offers the way in, and on a device with no space yet it offers the system's
 * setup. [ID_UNLOCK] opens the unlock flow of the existing locked space; [ID_SETUP] opens the system settings
 * where a space is set up. While the space is unlocked there is no synthetic entry and its real entries are
 * searched instead, and without Android 15+ and the home role there never is one.
 */
object PrivateSpaceSearchEntry {
    const val ID_UNLOCK = "private-space-unlock"
    const val ID_SETUP = "private-space-setup"

    /** Whether [id] names the synthetic row rather than an app: its own two ids can never collide with an app's. */
    fun isSynthetic(id: String): Boolean = id == ID_UNLOCK || id == ID_SETUP

    fun entry(id: String, title: String, alternateTitle: String): SearchEntry = SearchEntry(
        source = SearchSource.Apps,
        id = id,
        title = title,
        fields = listOf(SearchField(alternateTitle, FieldRole.Shown)),
        // No usage key: nothing about the private space is recorded (app index rule 56).
        usageKey = null,
        profile = ProfileKind.Private,
    )
}

/**
 * The synthetic entry for this index, or null when search must offer none: an unlocked space is searched through
 * its real entries, and a device without the entry available (see [AppIndex.isPrivateSpaceEntryAvailable]) offers
 * nothing. A locked space that the system hides gives the entry too (rule 55; acceptance 17).
 */
fun AppIndex.privateSpaceSearchEntry(title: String, alternateTitle: String): SearchEntry? =
    privateSpaceSearchEntryId()?.let { PrivateSpaceSearchEntry.entry(it, title, alternateTitle) }

/**
 * The id of the synthetic entry this index offers right now, or null when it offers none. A surface that maps a
 * result back to a row asks this, so a stale answer for a space that has since unlocked shows nothing (rule 63).
 */
fun AppIndex.privateSpaceSearchEntryId(): String? = when {
    privateSpace?.isLocked == false -> null
    privateSpace != null -> PrivateSpaceSearchEntry.ID_UNLOCK
    isPrivateSpaceEntryAvailable -> PrivateSpaceSearchEntry.ID_SETUP
    else -> null
}

/** The entry in this device's language, with the other supported language as a searchable text. */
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

// The configuration copy only reads the bundled other-language string; it never becomes the app locale.
@SuppressLint("AppBundleLocaleChanges")
private fun Context.stringIn(locale: Locale, @StringRes resource: Int): String {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration).getString(resource)
}

private const val CZECH_LANGUAGE = "cs"
