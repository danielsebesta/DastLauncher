package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.backup.ImportRefusal
import dev.sebesta.dastlauncher.data.backup.ReadRefusal
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * Why nothing changed, in the user's language. The codec's own messages are English constants and cannot be
 * string resources, so each reason it reports is mapped to one here.
 */
internal enum class BackupRefusal(@StringRes val message: Int) {
    /** Bytes that are not a document this launcher wrote, or not text at all. */
    INVALID_FILE(R.string.backup_error_invalid_file),

    /** A JSON document, but not a DastLauncher backup (rule 52). */
    WRONG_FORMAT(R.string.backup_error_wrong_format),

    /** Over the format's 5 MB ceiling (rule 50). */
    TOO_LARGE(R.string.backup_error_too_large),

    /** The app index has not loaded, and an import now would wipe the layout (rule 53). */
    APP_LIST_NOT_LOADED(R.string.backup_error_app_list_not_loaded),

    /** The data on this phone came from another install: nothing is written on top of it (issue #54). */
    OTHER_INSTALL(R.string.backup_error_other_install),

    /** The provider refused the stream, or the file read stopped before the document was whole. */
    READ_FAILED(R.string.backup_error_read_failed),

    /** The provider refused the stream the save picker returned. */
    WRITE_FAILED(R.string.backup_error_write_failed),

    /** The file's encryption header is one this build cannot open. */
    ENCRYPTION_UNSUPPORTED(R.string.backup_error_encryption_unsupported),

    /** The write of a confirmed plan stopped: storage is as it was before it (rule 58). */
    RESTORE_FAILED(R.string.backup_error_restore_failed),
    ;

    /** True when picking another file can help, which the dialog offers beside its close. */
    val canChooseAnotherFile: Boolean
        get() = this == INVALID_FILE ||
            this == WRONG_FORMAT ||
            this == TOO_LARGE ||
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
