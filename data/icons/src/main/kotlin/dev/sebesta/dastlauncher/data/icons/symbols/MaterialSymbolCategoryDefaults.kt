package dev.sebesta.dastlauncher.data.icons.symbols

import android.content.pm.ApplicationInfo

object MaterialSymbolCategoryDefaults {
    fun symbolFor(category: Int?, intentSymbol: String?, packageName: String): String? =
        if (packageName in KEEP_OWN_ICON) {
            null
        } else {
            val intent = intentSymbol?.takeIf(MaterialSymbolCatalog::contains)
            packageName.knownPackageSymbol()
                ?: intent.takeIf { category == ApplicationInfo.CATEGORY_PRODUCTIVITY }
                ?: category.categorySymbol()
                ?: intent
        }

    fun symbolFor(category: Int?, packageName: String): String? = symbolFor(category, null, packageName)

    private val KEEP_OWN_ICON = setOf(
        "com.android.contacts",
        "com.google.android.contacts",
        "com.samsung.android.app.contacts",
    )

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

        "com.android.camera",
        "com.android.camera2",
        "com.google.android.GoogleCamera",
        "com.sec.android.app.camera",
        -> "photo_camera"

        "com.android.calendar",
        "com.google.android.calendar",
        "com.samsung.android.calendar",
        "ws.xsoh.etar",
        -> "calendar_today"

        "com.android.settings",
        "com.samsung.android.app.settings",
        -> "settings"

        "com.google.android.apps.nbu.files",
        "com.google.android.documentsui",
        "com.android.documentsui",
        "com.android.fileexplorer",
        "com.sec.android.app.myfiles",
        "com.samsung.android.app.myfiles",
        -> "folder"

        "com.google.android.deskclock",
        "com.android.deskclock",
        "com.sec.android.app.clockpackage",
        -> "schedule"

        "com.google.android.calculator",
        "com.android.calculator2",
        "com.sec.android.app.popupcalculator",
        -> "calculate"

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
        ApplicationInfo.CATEGORY_ACCESSIBILITY -> "shield"
        null -> null
        else -> null
    }
}
