package dev.sebesta.dastlauncher.core.datastore

import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.AndroidSQLiteDriver
import java.io.File

/**
 * Room's [SQLiteDriver] that treats an unreadable database file as disposable. Room hands [open] the resolved
 * file path; when opening or preparing on a corrupt file the driver deletes the file and its journal siblings and
 * retries once on a fresh, empty database, so a damaged store recreates its schema on the next open instead of
 * crashing every launch. Other SQLite failures still propagate.
 */
class RecreateOnCorruptionDriver(
    private val delegate: SQLiteDriver = AndroidSQLiteDriver(),
) : SQLiteDriver {
    override fun open(fileName: String): SQLiteConnection = GuardedConnection(fileName)

    private fun openFresh(name: String): SQLiteConnection {
        try {
            return delegate.open(name)
        } catch (e: SQLiteException) {
            if (!e.isCorruption()) throw e
            recreate(name)
            return delegate.open(name)
        }
    }

    private fun recreate(name: String) {
        File(name).delete()
        File("$name-wal").delete()
        File("$name-shm").delete()
        File("$name-journal").delete()
    }

    private fun SQLiteException.isCorruption(): Boolean =
        this is SQLiteDatabaseCorruptException ||
            message?.contains("malformed", ignoreCase = true) == true ||
            message?.contains("not a database", ignoreCase = true) == true ||
            message?.contains("corrupt", ignoreCase = true) == true

    private inner class GuardedConnection(private val name: String) : SQLiteConnection {
        private var current = openFresh(name)

        override fun prepare(sql: String): SQLiteStatement =
            try {
                current.prepare(sql)
            } catch (e: SQLiteException) {
                if (!e.isCorruption()) throw e
                current.close()
                recreate(name)
                current = openFresh(name)
                current.prepare(sql)
            }

        override fun inTransaction(): Boolean = current.inTransaction()

        override fun close() = current.close()
    }
}
