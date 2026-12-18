package dev.sebesta.dastlauncher.core.datastore

import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteStatement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Corruption classification and the single delete-and-retry of [RecreateOnCorruptionDriver], over a fake delegate.
 * Robolectric only because the Android SQLite exception types are stubs in plain unit tests.
 */
@RunWith(RobolectricTestRunner::class)
class RecreateOnCorruptionDriverTest {
    @get:Rule
    val folder = TemporaryFolder()

    private class FakeStatement : SQLiteStatement {
        override fun bindBlob(index: Int, value: ByteArray) = Unit

        override fun bindDouble(index: Int, value: Double) = Unit

        override fun bindLong(index: Int, value: Long) = Unit

        override fun bindText(index: Int, value: String) = Unit

        override fun bindNull(index: Int) = Unit

        override fun getBlob(index: Int): ByteArray = ByteArray(0)

        override fun getDouble(index: Int): Double = 0.0

        override fun getLong(index: Int): Long = 0

        override fun getText(index: Int): String = ""

        override fun isNull(index: Int): Boolean = true

        override fun getColumnCount(): Int = 0

        override fun getColumnName(index: Int): String = ""

        override fun getColumnType(index: Int): Int = 0

        override fun step(): Boolean = false

        override fun reset() = Unit

        override fun clearBindings() = Unit

        override fun close() = Unit
    }

    private class FakeConnection(private val prepareFailure: SQLiteException? = null) : SQLiteConnection {
        var closed = false
        var prepares = 0

        override fun prepare(sql: String): SQLiteStatement {
            prepares++
            prepareFailure?.let { throw it }
            return FakeStatement()
        }

        override fun inTransaction(): Boolean = true

        override fun close() {
            closed = true
        }
    }

    private class FakeDriver(
        private val openFailures: MutableList<SQLiteException> = mutableListOf(),
        private val connections: MutableList<FakeConnection> = mutableListOf(),
    ) : SQLiteDriver {
        var opens = 0
        val opened = mutableListOf<FakeConnection>()

        override fun open(fileName: String): SQLiteConnection {
            opens++
            if (openFailures.isNotEmpty()) throw openFailures.removeAt(0)
            val connection = if (connections.isNotEmpty()) connections.removeAt(0) else FakeConnection()
            opened += connection
            return connection
        }
    }

    private fun plantDatabase(): File {
        val database = File(folder.root, "library.db").apply { writeText("corrupt") }
        listOf("-wal", "-shm", "-journal").forEach { File("${database.path}$it").writeText("corrupt") }
        return database
    }

    private fun assertDatabaseDeleted(database: File) {
        assertFalse(database.exists())
        listOf("-wal", "-shm", "-journal").forEach { assertFalse(File("${database.path}$it").exists()) }
    }

    @Test
    fun `a corrupt open deletes the file and its journals and retries once`() {
        val database = plantDatabase()
        val delegate = FakeDriver(openFailures = mutableListOf(SQLiteDatabaseCorruptException("corrupt")))

        val connection = RecreateOnCorruptionDriver(delegate).open(database.path)

        assertEquals(2, delegate.opens)
        assertDatabaseDeleted(database)
        assertTrue(connection.inTransaction())
    }

    @Test
    fun `corruption messages are recognised whatever their case`() {
        for (message in listOf("database disk image is MALFORMED", "file is not a database", "Corrupt header")) {
            val database = plantDatabase()
            val delegate = FakeDriver(openFailures = mutableListOf(SQLiteException(message)))

            RecreateOnCorruptionDriver(delegate).open(database.path)

            assertEquals(message, 2, delegate.opens)
            assertDatabaseDeleted(database)
        }
    }

    @Test
    fun `a non corruption open failure propagates and deletes nothing`() {
        val database = plantDatabase()
        val delegate = FakeDriver(openFailures = mutableListOf(SQLiteException("disk I/O error")))

        try {
            RecreateOnCorruptionDriver(delegate).open(database.path)
            fail("expected the failure to propagate")
        } catch (expected: SQLiteException) {
            assertEquals("disk I/O error", expected.message)
        }

        assertEquals(1, delegate.opens)
        assertTrue(database.exists())
    }

    @Test
    fun `a corrupt prepare closes deletes reopens and prepares again`() {
        val database = plantDatabase()
        val corrupt = FakeConnection(SQLiteDatabaseCorruptException("corrupt"))
        val fresh = FakeConnection()
        val delegate = FakeDriver(connections = mutableListOf(corrupt, fresh))
        val connection = RecreateOnCorruptionDriver(delegate).open(database.path)

        connection.prepare("SELECT 1")

        assertTrue(corrupt.closed)
        assertDatabaseDeleted(database)
        assertEquals(2, delegate.opens)
        assertEquals(1, fresh.prepares)
        connection.close()
        assertTrue(fresh.closed)
    }

    @Test
    fun `a non corruption prepare failure propagates without reopening`() {
        val database = plantDatabase()
        val failing = FakeConnection(SQLiteException("no such table: favourites"))
        val delegate = FakeDriver(connections = mutableListOf(failing))
        val connection = RecreateOnCorruptionDriver(delegate).open(database.path)

        try {
            connection.prepare("SELECT 1")
            fail("expected the failure to propagate")
        } catch (expected: SQLiteException) {
            assertEquals("no such table: favourites", expected.message)
        }

        assertEquals(1, delegate.opens)
        assertFalse(failing.closed)
        assertTrue(database.exists())
    }

    @Test
    fun `a second corrupt prepare propagates instead of retrying forever`() {
        val database = plantDatabase()
        val delegate = FakeDriver(
            connections = mutableListOf(
                FakeConnection(SQLiteDatabaseCorruptException("corrupt")),
                FakeConnection(SQLiteDatabaseCorruptException("still corrupt")),
            ),
        )
        val connection = RecreateOnCorruptionDriver(delegate).open(database.path)

        try {
            connection.prepare("SELECT 1")
            fail("expected the second failure to propagate")
        } catch (expected: SQLiteDatabaseCorruptException) {
            assertEquals("still corrupt", expected.message)
        }

        assertEquals(2, delegate.opens)
    }
}
