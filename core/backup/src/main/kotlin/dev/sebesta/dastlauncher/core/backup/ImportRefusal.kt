package dev.sebesta.dastlauncher.core.backup

enum class ImportRefusal {
    APP_LIST_NOT_LOADED,
    ;

    val message: String
        get() = when (this) {
            APP_LIST_NOT_LOADED -> BackupCodec.APP_LIST_NOT_LOADED
        }
}
