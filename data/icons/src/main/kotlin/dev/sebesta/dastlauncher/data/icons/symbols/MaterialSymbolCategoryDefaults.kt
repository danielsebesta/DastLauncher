package dev.sebesta.dastlauncher.data.icons.symbols

import android.content.pm.ApplicationInfo

/**
 * Suggested default bundled symbols by Play category and well-known intent packages.
 * Returns null when there is no confident match (picker may still offer the full catalog).
 */
object MaterialSymbolCategoryDefaults {
    fun symbolFor(category: Int?, packageName: String): String? =
        packageName.knownPackageSymbol() ?: category.categorySymbol()

    private fun String.knownPackageSymbol(): String? = when (this) {
        "com.android.dialer",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        -> "phone"

        "com.android.chrome",
        "com.google.android.apps.chrome",
        "org.mozilla.firefox",
        "com.brave.browser",
        -> "public"

        "com.android.camera2",
        "com.google.android.GoogleCamera",
        -> "photo_camera"

        "com.google.android.apps.photos",
        "com.android.gallery3d",
        -> "photo_library"

        "com.google.android.gm",
        "com.microsoft.office.outlook",
        -> "mail"

        "com.google.android.apps.maps",
        -> "map"

        "com.google.android.music",
        "com.spotify.music",
        -> "music_note"

        else -> null
    }

    private fun Int?.categorySymbol(): String? = when (this) {
        ApplicationInfo.CATEGORY_GAME -> "sports_esports"
        ApplicationInfo.CATEGORY_AUDIO -> "music_note"
        ApplicationInfo.CATEGORY_VIDEO -> "movie"
        ApplicationInfo.CATEGORY_IMAGE -> "photo_library"
        ApplicationInfo.CATEGORY_SOCIAL -> "chat"
        ApplicationInfo.CATEGORY_NEWS -> "newspaper"
        ApplicationInfo.CATEGORY_MAPS -> "map"
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> "checklist"
        null -> null
        else -> null
    }
}
