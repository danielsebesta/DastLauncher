package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

internal class FileBackupUndoCopyStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : BackupUndoCopyStore {
    override suspend fun save(bytes: ByteArray): Unit = withContext(Dispatchers.IO) {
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

    override suspend fun read(): ByteArray? = withContext(Dispatchers.IO) {
        file(context).takeIf { it.isFile }?.readBytes()
    }

    override suspend fun clear(): Unit = withContext(Dispatchers.IO) {
        file(context).delete()
    }

    internal companion object {
        const val FILE_NAME: String = "backup-undo.json"

        fun file(context: Context): File = File(context.noBackupFilesDir, FILE_NAME)
    }
}
