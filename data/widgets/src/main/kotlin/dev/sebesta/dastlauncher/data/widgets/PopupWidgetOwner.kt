package dev.sebesta.dastlauncher.data.widgets

sealed interface PopupWidgetOwner {
    val key: String

    data class App(val packageName: String, val profileSerial: Long) : PopupWidgetOwner {
        override val key: String get() = "app:$packageName:$profileSerial"
    }

    data class Folder(val folderId: Long) : PopupWidgetOwner {
        override val key: String get() = "folder:$folderId"
    }

    companion object {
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
