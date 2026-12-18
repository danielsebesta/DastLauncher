package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * The rule-59 copy in the no-backup directory: the platform keeps that directory out of cloud backup and device
 * transfer, so the copy never travels to another phone (and the install-ID guard resets it like every other
 * store, registered in the backup module). It holds one backup document, the state before the last import.
 */
internal class FileBackupUndoCopyStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : BackupUndoCopyStore {
    override suspend fun save(bytes: ByteArray): Unit = withContext(Dispatchers.IO) {
        // Write beside the copy and rename over it, so a process death mid-write leaves the
        // previous undo copy intact instead of a truncated one.
        val target = file(context)
        val temp = File(target.parentFile, "$FILE_NAME.tmp")
        try {
            temp.writeBytes(bytes)
            if (!temp.renameTo(target)) {
                target.writeBytes(bytes)
            }
        } finally {
            temp.delete()
        }
    }

    internal companion object {
        const val FILE_NAME: String = "backup-undo.json"

        fun file(context: Context): File = File(context.noBackupFilesDir, FILE_NAME)
    }
}
