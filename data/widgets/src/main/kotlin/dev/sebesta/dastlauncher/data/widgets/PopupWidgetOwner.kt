package dev.sebesta.dastlauncher.data.widgets

/**
 * What a widget placed inside a popup belongs to (parity W7 and W8): the app whose popup it sits in, or the
 * folder whose sheet it sits in. [key] is what `widget_placements.hostAppKey` stores and what the backup's
 * `hostAppKey` field names, so one string identifies the owner on disk and in a backup file.
 */
sealed interface PopupWidgetOwner {
    val key: String

    /** The popup of one app entry: its package in one profile. Two activities of the same app share the widget. */
    data class App(val packageName: String, val profileSerial: Long) : PopupWidgetOwner {
        override val key: String get() = "app:$packageName:$profileSerial"
    }

    /** The sheet of one folder. Folder widgets pick from every provider; folders stay favourites-only (P11). */
    data class Folder(val folderId: Long) : PopupWidgetOwner {
        override val key: String get() = "folder:$folderId"
    }

    companion object {
        /** The owner a stored [key] names, or null for a key this version does not write. */
        fun fromKey(key: String): PopupWidgetOwner? = when {
            key.startsWith("folder:") ->
                key.removePrefix("folder:").toLongOrNull()?.let(::Folder)

            key.startsWith("app:") -> {
                val parts = key.removePrefix("app:").split(':')
                val packageName = parts.getOrNull(0)?.takeIf { it.isNotBlank() }
                val serial = parts.getOrNull(1)?.toLongOrNull()
                if (packageName != null && serial != null) App(packageName, serial) else null
            }

            else -> null
        }
    }
}
