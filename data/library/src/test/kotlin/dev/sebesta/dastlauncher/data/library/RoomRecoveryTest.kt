package dev.sebesta.dastlauncher.data.library

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.RecreateOnCorruptionDriver
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** The file-level fallbacks the production builders in [LibraryModule] rely on: downgrade and corruption. */
@RunWith(RobolectricTestRunner::class)
class RoomRecoveryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a corrupted file is recreated empty instead of crashing`() = runTest {
        val file = File(context.cacheDir, "recovery-corrupt.db")
        file.delete()
        try {
            open(file).useDatabase { database ->
                database.favouriteDao().insert(slot("one"))
            }
            file.writeText("this is not a sqlite database")

            open(file).useDatabase { database ->
                assertTrue(database.favouriteDao().list().isEmpty())
            }
        } finally {
            file.delete()
            File("${file.path}-wal").delete()
            File("${file.path}-shm").delete()
        }
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a downgrade recreates the database without an exception`() = runTest {
        val file = File(context.cacheDir, "recovery-downgrade.db")
        file.delete()
        try {
            open(file).useDatabase { database ->
                database.favouriteDao().insert(slot("one"))
            }
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { raw ->
                raw.version = CURRENT_VERSION + 1
            }

            open(file).useDatabase { database ->
                assertTrue(database.favouriteDao().list().isEmpty())
            }
        } finally {
            file.delete()
            File("${file.path}-wal").delete()
            File("${file.path}-shm").delete()
        }
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the 1 to 2 migration keeps the rows written before it`() = runTest {
        val connection = AndroidSQLiteDriver().open(":memory:")
        try {
            connection.execSQL(
                "CREATE TABLE favourite_slot (identity TEXT NOT NULL, position INTEGER NOT NULL, " +
                    "kind TEXT NOT NULL, packageName TEXT, activityClass TEXT, shortcutId TEXT, profile TEXT, " +
                    "folderId INTEGER, PRIMARY KEY(identity))",
            )
            connection.execSQL(
                "INSERT INTO favourite_slot (identity, position, kind) VALUES ('slot-1', 0, 'app')",
            )

            LibraryDatabase.MIGRATION_1_2.migrate(connection)

            val row = connection.prepare("SELECT identity FROM favourite_slot WHERE identity = 'slot-1'")
            assertTrue(row.step())
            assertEquals("slot-1", row.getText(0))
            row.close()
            connection.execSQL("SELECT COUNT(*) FROM popup_content")
        } finally {
            connection.close()
        }
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the 2 to 3 migration adds the listed shortcut table`() = runTest {
        val connection = AndroidSQLiteDriver().open(":memory:")
        try {
            LibraryDatabase.MIGRATION_2_3.migrate(connection)
            connection.execSQL(
                "INSERT INTO listed_shortcut (identity, packageName, shortcutId, profile) " +
                    "VALUES ('listed-1', 'org.example', 'pwa', 'personal')",
            )
            val row = connection.prepare("SELECT shortcutId FROM listed_shortcut WHERE identity = 'listed-1'")
            assertTrue(row.step())
            assertEquals("pwa", row.getText(0))
            row.close()
        } finally {
            connection.close()
        }
    }

    private fun open(file: File): LibraryDatabase =
        Room.databaseBuilder<LibraryDatabase>(context, file.absolutePath)
            .addMigrations(LibraryDatabase.MIGRATION_1_2, LibraryDatabase.MIGRATION_2_3)
            .fallbackToDestructiveMigrationOnDowngrade()
            .setDriver(RecreateOnCorruptionDriver())
            .build()

    private suspend fun <T> LibraryDatabase.useDatabase(block: suspend (LibraryDatabase) -> T): T {
        try {
            return block(this)
        } finally {
            close()
        }
    }

    private fun slot(identity: String) = FavouriteSlotEntity(
        identity = identity,
        position = 0,
        kind = KIND_APP,
        packageName = "org.example",
        activityClass = "org.example.Main",
        shortcutId = null,
        profile = PROFILE_PERSONAL,
        folderId = null,
    )

    private companion object {
        const val CURRENT_VERSION = 4
        const val TEST_TIMEOUT_MILLIS = 20_000L
    }
}
