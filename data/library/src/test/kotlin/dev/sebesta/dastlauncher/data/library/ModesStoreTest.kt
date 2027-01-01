package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ModesStoreTest {
    private val database = Room
        .inMemoryDatabaseBuilder<LibraryDatabase>(ApplicationProvider.getApplicationContext<Context>())
        .build()
    private val store = RoomModesStore(database)

    @After
    fun closeDatabase() {
        database.close()
    }

    private fun entry(pkg: String, kind: ProfileKind = ProfileKind.Personal) =
        ModeEntry(pkg, "$pkg.Main", kind)

    @Test
    fun `modes round trip in order with schedule and tag`() = runTest {
        val work = LauncherMode(
            id = "work",
            name = "Work",
            favourites = listOf(entry("com.example.mail"), entry("com.example.chat", ProfileKind.Work)),
            hidden = listOf(entry("com.example.game")),
            schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5), startMinute = 540, endMinute = 1020),
            nfcTagId = "tag-1",
            followsDoNotDisturb = true,
        )
        val stored = store.replaceAll(listOf(work, LauncherMode(id = "home", name = "Home")))
        assertEquals(listOf("work", "home"), stored.map { it.id })
        assertEquals(stored, store.modes.first())
        assertEquals(work.favourites, stored.first().favourites)
        assertEquals(work.schedule, stored.first().schedule)
        assertEquals(listOf(true, false), stored.map { it.followsDoNotDisturb })
    }

    @Test
    fun `a private entry is never stored`() = runTest {
        val poisoned = LauncherMode(
            id = "work",
            name = "Work",
            favourites = listOf(entry("com.example.secret", ProfileKind.Private)),
            hidden = listOf(entry("com.example.secret", ProfileKind.Private)),
        )
        val stored = store.replaceAll(listOf(poisoned))
        assertTrue(stored.single().favourites.isEmpty())
        assertTrue(stored.single().hidden.isEmpty())
        assertTrue(database.modeDao().listEntries().isEmpty())
    }

    @Test
    fun `replace all is whole-set and an empty set clears`() = runTest {
        store.replaceAll(listOf(LauncherMode(id = "a", name = "A"), LauncherMode(id = "b", name = "B")))
        store.replaceAll(listOf(LauncherMode(id = "c", name = "C")))
        assertEquals(listOf("c"), store.modes.first().map { it.id })
        store.replaceAll(emptyList())
        assertTrue(store.modes.first().isEmpty())
        assertTrue(database.modeDao().listModes().isEmpty())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the 3 to 4 migration adds mode tables and keeps existing rows`() = runTest {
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

            LibraryDatabase.MIGRATION_3_4.migrate(connection)
            LibraryDatabase.MIGRATION_3_4.migrate(connection)

            connection.execSQL(
                "INSERT INTO mode (id, name, position) VALUES ('work', 'Work', 0)",
            )
            connection.execSQL(
                "INSERT INTO mode_entry (modeId, list, position, packageName, activityName, profile) " +
                    "VALUES ('work', 'favourites', 0, 'org.example', 'org.example.Main', 'personal')",
            )
            val row = connection.prepare("SELECT identity FROM favourite_slot WHERE identity = 'slot-1'")
            assertTrue(row.step())
            assertEquals("slot-1", row.getText(0))
            row.close()
        } finally {
            connection.close()
        }
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the 4 to 5 migration keeps the modes and lets none follow do not disturb`() = runTest {
        val connection = AndroidSQLiteDriver().open(":memory:")
        try {
            LibraryDatabase.MIGRATION_3_4.migrate(connection)
            connection.execSQL("INSERT INTO mode (id, name, position, nfcTagId) VALUES ('work', 'Work', 0, 'tag-1')")

            LibraryDatabase.MIGRATION_4_5.migrate(connection)

            val row = connection.prepare("SELECT name, nfcTagId, followsDoNotDisturb FROM mode")
            assertTrue(row.step())
            assertEquals("Work", row.getText(0))
            assertEquals("tag-1", row.getText(1))
            assertEquals(0L, row.getLong(2))
            row.close()
        } finally {
            connection.close()
        }
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `modes saved before the monochrome look keep their colors`() = runTest {
        val connection = AndroidSQLiteDriver().open(":memory:")
        try {
            LibraryDatabase.MIGRATION_3_4.migrate(connection)
            LibraryDatabase.MIGRATION_4_5.migrate(connection)
            LibraryDatabase.MIGRATION_5_6.migrate(connection)
            LibraryDatabase.MIGRATION_6_7.migrate(connection)
            connection.execSQL("INSERT INTO mode (id, name, position, background) VALUES ('d', 'Detox', 0, 'Black')")
            LibraryDatabase.MIGRATION_7_8.migrate(connection)
            connection.prepare("SELECT name, background, monochrome FROM mode").use { row ->
                assertTrue(row.step())
                assertEquals("Detox", row.getText(0))
                assertEquals("Black", row.getText(1))
                assertEquals(0L, row.getLong(2))
            }
        } finally {
            connection.close()
        }
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `focus migration keeps mode choices and clears the old wallpaper and device columns`() = runTest {
        val connection = AndroidSQLiteDriver().open(":memory:")
        try {
            LibraryDatabase.MIGRATION_3_4.migrate(connection)
            LibraryDatabase.MIGRATION_4_5.migrate(connection)
            LibraryDatabase.MIGRATION_5_6.migrate(connection)
            connection.execSQL(
                "INSERT INTO mode (id, name, position, wallpaperRef, nfcTagId, onCharging) " +
                    "VALUES ('work', 'Work', 0, 'old-wallpaper', 'tag-1', 1)",
            )
            connection.execSQL(
                "INSERT INTO mode_entry VALUES ('work', 'hidden', 0, 'org.chat', 'Main', 'personal')",
            )
            LibraryDatabase.MIGRATION_6_7.migrate(connection)
            connection.prepare("SELECT name, wallpaperRef, nfcTagId, background FROM mode").use { row ->
                assertTrue(row.step())
                assertEquals("Work", row.getText(0))
                assertTrue(row.isNull(1))
                assertEquals("tag-1", row.getText(2))
                assertTrue(row.isNull(3))
            }
            connection.prepare("PRAGMA table_info(mode)").use { columns ->
                val names = buildSet { while (columns.step()) add(columns.getText(1)) }
                assertTrue(names.none { it in setOf("onCharging", "onHeadphones", "bluetoothKey") })
            }
            connection.prepare("SELECT packageName FROM mode_entry").use { row ->
                assertTrue(row.step())
                assertEquals("org.chat", row.getText(0))
            }
        } finally {
            connection.close()
        }
    }

    private companion object {
        const val TEST_TIMEOUT_MILLIS = 20_000L
    }
}
