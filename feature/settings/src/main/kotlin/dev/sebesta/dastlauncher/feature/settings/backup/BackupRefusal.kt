package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.backup.ImportRefusal
import dev.sebesta.dastlauncher.data.backup.ReadRefusal
import dev.sebesta.dastlauncher.feature.settings.R

internal enum class BackupRefusal(@StringRes val message: Int) {
    INVALID_FILE(R.string.backup_error_invalid_file),

    WRONG_FORMAT(R.string.backup_error_wrong_format),

    TOO_LARGE(R.string.backup_error_too_large),

    OTHER_LAUNCHER(R.string.backup_error_other_launcher),

    APP_LIST_NOT_LOADED(R.string.backup_error_app_list_not_loaded),

    OTHER_INSTALL(R.string.backup_error_other_install),

    READ_FAILED(R.string.backup_error_read_failed),

    WRITE_FAILED(R.string.backup_error_write_failed),

    ENCRYPTION_UNSUPPORTED(R.string.backup_error_encryption_unsupported),

    RESTORE_FAILED(R.string.backup_error_restore_failed),
    ;

    val canChooseAnotherFile: Boolean
        get() = this == INVALID_FILE ||
            this == WRONG_FORMAT ||
            this == TOO_LARGE ||
            this == OTHER_LAUNCHER ||
            this == APP_LIST_NOT_LOADED ||
            this == READ_FAILED ||
            this == ENCRYPTION_UNSUPPORTED

    companion object {
        fun of(reason: ReadRefusal): BackupRefusal = when (reason) {
            ReadRefusal.UNREADABLE -> INVALID_FILE
            ReadRefusal.WRONG_FORMAT -> WRONG_FORMAT
            ReadRefusal.TOO_LARGE -> TOO_LARGE
        }

        fun of(reason: ImportRefusal): BackupRefusal = when (reason) {
            ImportRefusal.APP_LIST_NOT_LOADED -> APP_LIST_NOT_LOADED
        }
    }
}
