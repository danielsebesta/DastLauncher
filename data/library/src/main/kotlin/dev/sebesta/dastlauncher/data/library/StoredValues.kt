package dev.sebesta.dastlauncher.data.library

internal const val KIND_APP = "app"
internal const val KIND_SHORTCUT = "shortcut"
internal const val KIND_FOLDER = "folder"

internal const val PROFILE_PERSONAL = "personal"
internal const val PROFILE_WORK = "work"

internal const val HIDDEN_SEARCH_ONLY = "search_only"
internal const val HIDDEN_NEVER = "never"

/** The app sheet accepts 50 characters. A longer label is refused rather than cut. */
internal const val MAX_CUSTOM_LABEL_LENGTH = 50

/** A new folder's name field accepts 30 characters and cannot be empty. */
internal const val MAX_FOLDER_NAME_LENGTH = 30

private const val SEPARATOR = "\u001f"

internal fun folderIdentity(folderId: Long): String = "folder$SEPARATOR$folderId"

internal fun AppKey.identity(): String? = appIdentity(packageName, activityClass, profile)

internal fun ShortcutKey.identity(): String? = shortcutIdentity(packageName, shortcutId, profile)

internal fun LibraryTarget.identity(): String? = when (this) {
    is LibraryTarget.App -> key.identity()
    is LibraryTarget.Shortcut -> key.identity()
}

internal fun ProfileKind.stored(): String? = when (this) {
    ProfileKind.Personal -> PROFILE_PERSONAL
    ProfileKind.Work -> PROFILE_WORK
    ProfileKind.Private -> null
}

internal fun parseProfile(stored: String): ProfileKind = when (stored) {
    PROFILE_PERSONAL -> ProfileKind.Personal
    PROFILE_WORK -> ProfileKind.Work
    else -> error("Unexpected profile kind $stored")
}

private fun appIdentity(packageName: String, activityClass: String, profile: ProfileKind): String? {
    val profileName = profile.stored() ?: return null
    if (packageName.isBlank() || activityClass.isBlank()) return null
    return listOf(KIND_APP, packageName, activityClass, profileName).joinToString(separator = SEPARATOR)
}

private fun shortcutIdentity(packageName: String, shortcutId: String, profile: ProfileKind): String? {
    val profileName = profile.stored() ?: return null
    if (packageName.isBlank() || shortcutId.isBlank()) return null
    return listOf(KIND_SHORTCUT, packageName, shortcutId, profileName).joinToString(separator = SEPARATOR)
}
