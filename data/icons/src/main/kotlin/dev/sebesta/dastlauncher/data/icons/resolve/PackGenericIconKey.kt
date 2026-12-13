package dev.sebesta.dastlauncher.data.icons.resolve

import android.content.pm.ApplicationInfo

/**
 * Community generic drawable keys some packs map with a `:KEY` component suffix or a lone `:KEY` component.
 * [lookupOrder] is the only order DastLauncher tries them in after an exact component match.
 */
internal enum class PackGenericIconKey(val token: String) {
    Folder(":FOLDER"),
    Phone(":PHONE"),
    Sms(":SMS"),
    Camera(":CAMERA"),
    Browser(":BROWSER"),
    Calendar(":CALENDAR"),
    Contacts(":CONTACTS"),
    Email(":EMAIL"),
    Gallery(":GALLERY"),
    Maps(":MAPS"),
    Music(":MUSIC"),
    News(":NEWS"),
    Notes(":NOTES"),
    Settings(":SETTINGS"),
    Todo(":TODO"),
    ;

    companion object {
        val lookupOrder: List<PackGenericIconKey> = entries

        fun fromToken(token: String): PackGenericIconKey? = entries.firstOrNull { key -> key.token == token }
    }
}

/** Suggested generic keys for one launcher activity, highest confidence first; duplicates removed. */
internal object PackGenericIconKeySuggestions {
    fun forActivity(packageName: String, className: String, category: Int?): List<PackGenericIconKey> =
        buildList {
            packageName.knownPackageKeys().forEach { add(it) }
            className.knownActivityKeys().forEach { add(it) }
            category?.categoryKeys()?.forEach { add(it) }
        }.distinct()
}

private fun String.knownPackageKeys(): List<PackGenericIconKey> = when (this) {
    "com.android.dialer",
    "com.google.android.dialer",
    "com.samsung.android.dialer",
    -> listOf(PackGenericIconKey.Phone)

    "com.android.contacts",
    "com.google.android.contacts",
    -> listOf(PackGenericIconKey.Contacts)

    "com.android.mms",
    "com.google.android.apps.messaging",
    -> listOf(PackGenericIconKey.Sms)

    "com.android.camera2",
    "com.google.android.GoogleCamera",
    -> listOf(PackGenericIconKey.Camera)

    "com.android.chrome",
    "com.google.android.apps.chrome",
    "org.mozilla.firefox",
    "com.brave.browser",
    -> listOf(PackGenericIconKey.Browser)

    "com.google.android.calendar",
    "com.android.calendar",
    -> listOf(PackGenericIconKey.Calendar)

    "com.google.android.gm",
    "com.microsoft.office.outlook",
    -> listOf(PackGenericIconKey.Email)

    "com.google.android.apps.photos",
    "com.android.gallery3d",
    -> listOf(PackGenericIconKey.Gallery)

    "com.google.android.apps.maps",
    -> listOf(PackGenericIconKey.Maps)

    "com.google.android.music",
    "com.spotify.music",
    -> listOf(PackGenericIconKey.Music)

    "com.android.settings",
    -> listOf(PackGenericIconKey.Settings)

    else -> emptyList()
}

private fun String.knownActivityKeys(): List<PackGenericIconKey> = when {
    contains("dialer", ignoreCase = true) -> listOf(PackGenericIconKey.Phone)

    contains("camera", ignoreCase = true) -> listOf(PackGenericIconKey.Camera)

    contains("browser", ignoreCase = true) || contains("chrome", ignoreCase = true) ->
        listOf(PackGenericIconKey.Browser)

    else -> emptyList()
}

private fun Int.categoryKeys(): List<PackGenericIconKey> = when (this) {
    ApplicationInfo.CATEGORY_GAME -> emptyList()
    ApplicationInfo.CATEGORY_AUDIO -> listOf(PackGenericIconKey.Music)
    ApplicationInfo.CATEGORY_VIDEO -> listOf(PackGenericIconKey.Gallery)
    ApplicationInfo.CATEGORY_IMAGE -> listOf(PackGenericIconKey.Gallery)
    ApplicationInfo.CATEGORY_SOCIAL -> listOf(PackGenericIconKey.Email)
    ApplicationInfo.CATEGORY_NEWS -> listOf(PackGenericIconKey.News)
    ApplicationInfo.CATEGORY_MAPS -> listOf(PackGenericIconKey.Maps)
    ApplicationInfo.CATEGORY_PRODUCTIVITY -> listOf(PackGenericIconKey.Notes, PackGenericIconKey.Todo)
    else -> emptyList()
}

internal fun PackGenericIconKey.matchesComponent(component: String): Boolean =
    component == token || component.endsWith(token)
