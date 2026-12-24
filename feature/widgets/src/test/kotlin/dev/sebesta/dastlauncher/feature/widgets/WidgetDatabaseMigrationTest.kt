package dev.sebesta.dastlauncher.feature.widgets

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.data.RoomWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WidgetDatabaseMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val dbName = "w-mig.db"

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
    }

    @Test
    @Suppress("LongMethod")
    fun `migrates v1 to v2`() = runTest {
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            sqlite.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `widget_placements` (
                    `uuid` TEXT NOT NULL,
                    `appWidgetId` INTEGER,
                    `providerPackage` TEXT NOT NULL,
                    `providerClass` TEXT NOT NULL,
                    `profileKind` TEXT NOT NULL,
                    `profileSerial` INTEGER,
                    `surface` TEXT NOT NULL,
                    `heightDp` INTEGER NOT NULL,
                    `savedLabel` TEXT NOT NULL,
                    `isPendingConfig` INTEGER NOT NULL,
                    PRIMARY KEY(`uuid`)
                )
                """.trimIndent(),
            )
            sqlite.execSQL(
                """
                INSERT INTO widget_placements (
                    uuid, appWidgetId, providerPackage, providerClass, profileKind,
                    profileSerial, surface, heightDp, savedLabel, isPendingConfig
                ) VALUES (
                    'legacy-1', 42, 'dev.example', 'dev.example.Widget', 'personal',
                    0, 'home_inline', 144, 'Weather', 0
                )
                """.trimIndent(),
            )
            sqlite.version = 1
        }

        val migrated = Room.databaseBuilder<WidgetDatabase>(context, dbName)
            .addMigrations(
                WidgetDatabase.MIGRATION_1_2,
                WidgetDatabase.MIGRATION_2_3,
                WidgetDatabase.MIGRATION_3_4,
                WidgetDatabase.MIGRATION_4_5,
                WidgetDatabase.MIGRATION_5_6,
            )
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        try {
            val store = RoomWidgetPlacementStore(migrated)
            val loaded = store.observeHomeInlineList().first().single()

            assertEquals("legacy-1", loaded.uuid)
            assertEquals(42, loaded.appWidgetId)
            assertEquals("dev.example", loaded.provider.packageName)
            assertEquals("dev.example.Widget", loaded.provider.className)
            assertEquals(WidgetProfileKind.Personal, loaded.profileKind)
            assertEquals(WidgetSurface.HomeInline, loaded.surface)
            assertEquals(144, loaded.heightDp)
            assertEquals("Weather", loaded.savedLabel)
            assertFalse(loaded.isPendingConfig)
            assertFalse(loaded.fullWidth)
            assertEquals(0, loaded.sortOrder)
            assertFalse(loaded.fillsScreen)
            assertFalse(loaded.replacesClock)

            store.setFullWidth("legacy-1", true)
            assertEquals(true, store.get("legacy-1")?.fullWidth)
            store.setFillsScreen("legacy-1", true)
            assertEquals(true, store.get("legacy-1")?.fillsScreen)
            store.setReplacesClock("legacy-1", true)
            assertEquals(true, store.get("legacy-1")?.replacesClock)
        } finally {
            migrated.close()
        }
    }

    @Test
    fun `migrates v2 to v3 with fill screen off`() = runTest {
        val name = "w-mig-2.db"
        val dbFile = context.getDatabasePath(name)
        dbFile.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            sqlite.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `widget_placements` (
                    `uuid` TEXT NOT NULL, `appWidgetId` INTEGER, `providerPackage` TEXT NOT NULL,
                    `providerClass` TEXT NOT NULL, `profileKind` TEXT NOT NULL, `profileSerial` INTEGER,
                    `surface` TEXT NOT NULL, `heightDp` INTEGER NOT NULL, `savedLabel` TEXT NOT NULL,
                    `isPendingConfig` INTEGER NOT NULL, `fullWidth` INTEGER NOT NULL DEFAULT 0,
                    `sortOrder` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`uuid`)
                )
                """.trimIndent(),
            )
            sqlite.execSQL(
                """
                INSERT INTO widget_placements (
                    uuid, appWidgetId, providerPackage, providerClass, profileKind,
                    profileSerial, surface, heightDp, savedLabel, isPendingConfig, fullWidth, sortOrder
                ) VALUES (
                    'v2', 3, 'dev.example', 'dev.example.Widget', 'personal',
                    0, 'home_inline', 80, 'Clock', 0, 1, 0
                )
                """.trimIndent(),
            )
            sqlite.version = 2
        }
        val migrated = Room.databaseBuilder<WidgetDatabase>(context, name)
            .addMigrations(
                WidgetDatabase.MIGRATION_2_3,
                WidgetDatabase.MIGRATION_3_4,
                WidgetDatabase.MIGRATION_4_5,
                WidgetDatabase.MIGRATION_5_6,
            )
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        try {
            val loaded = checkNotNull(RoomWidgetPlacementStore(migrated).get("v2"))
            assertEquals(true, loaded.fullWidth)
            assertFalse(loaded.fillsScreen)
            assertFalse(loaded.replacesClock)
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun `migrates v4 to v5 with stack membership empty`() = runTest {
        val name = "w-mig-4.db"
        val dbFile = context.getDatabasePath(name)
        dbFile.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            sqlite.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `widget_placements` (
                    `uuid` TEXT NOT NULL, `appWidgetId` INTEGER, `providerPackage` TEXT NOT NULL,
                    `providerClass` TEXT NOT NULL, `profileKind` TEXT NOT NULL, `profileSerial` INTEGER,
                    `surface` TEXT NOT NULL, `heightDp` INTEGER NOT NULL, `savedLabel` TEXT NOT NULL,
                    `isPendingConfig` INTEGER NOT NULL, `fullWidth` INTEGER NOT NULL DEFAULT 0,
                    `sortOrder` INTEGER NOT NULL DEFAULT 0, `fillsScreen` INTEGER NOT NULL DEFAULT 0,
                    `replacesClock` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`uuid`)
                )
                """.trimIndent(),
            )
            sqlite.execSQL(
                """
                INSERT INTO widget_placements (
                    uuid, appWidgetId, providerPackage, providerClass, profileKind,
                    profileSerial, surface, heightDp, savedLabel, isPendingConfig,
                    fullWidth, sortOrder, fillsScreen, replacesClock
                ) VALUES
                    ('a', 1, 'dev.example', 'dev.example.Widget', 'personal', 0,
                     'home_inline', 120, 'One', 0, 0, 0, 0, 0),
                    ('b', 2, 'dev.example', 'dev.example.Widget', 'personal', 0,
                     'home_inline', 120, 'Two', 0, 0, 1, 0, 0)
                """.trimIndent(),
            )
            sqlite.version = 4
        }
        val migrated = Room.databaseBuilder<WidgetDatabase>(context, name)
            .addMigrations(WidgetDatabase.MIGRATION_4_5, WidgetDatabase.MIGRATION_5_6)
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        try {
            val store = RoomWidgetPlacementStore(migrated)
            val loaded = store.list().associateBy { it.uuid }
            assertNull(loaded.getValue("a").stackId)
            assertEquals(0, loaded.getValue("a").stackOrder)
            assertTrue(store.stacks().isEmpty())

            assertTrue(store.stackTogether("a", "b"))
            val stack = store.stacks().single()
            assertEquals(2, stack.size)
            assertEquals(setOf("a", "b"), stack.memberUuids.toSet())
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun `migrates v5 to v6 with host app key empty`() = runTest {
        val name = "w-mig-5.db"
        val dbFile = context.getDatabasePath(name)
        dbFile.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { sqlite ->
            sqlite.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `widget_placements` (
                    `uuid` TEXT NOT NULL, `appWidgetId` INTEGER, `providerPackage` TEXT NOT NULL,
                    `providerClass` TEXT NOT NULL, `profileKind` TEXT NOT NULL, `profileSerial` INTEGER,
                    `surface` TEXT NOT NULL, `heightDp` INTEGER NOT NULL, `savedLabel` TEXT NOT NULL,
                    `isPendingConfig` INTEGER NOT NULL, `fullWidth` INTEGER NOT NULL DEFAULT 0,
                    `sortOrder` INTEGER NOT NULL DEFAULT 0, `fillsScreen` INTEGER NOT NULL DEFAULT 0,
                    `replacesClock` INTEGER NOT NULL DEFAULT 0, `stackId` TEXT,
                    `stackOrder` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`uuid`)
                )
                """.trimIndent(),
            )
            sqlite.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `widget_stacks` (
                    `stackId` TEXT NOT NULL, `surface` TEXT NOT NULL,
                    `sortOrder` INTEGER NOT NULL DEFAULT 0, `selectedPage` INTEGER NOT NULL DEFAULT 0,
                    PRIMARY KEY(`stackId`)
                )
                """.trimIndent(),
            )
            sqlite.execSQL(
                """
                INSERT INTO widget_placements (
                    uuid, appWidgetId, providerPackage, providerClass, profileKind,
                    profileSerial, surface, heightDp, savedLabel, isPendingConfig,
                    fullWidth, sortOrder, fillsScreen, replacesClock, stackId, stackOrder
                ) VALUES (
                    'home', 7, 'dev.example', 'dev.example.Widget', 'personal',
                    0, 'home_inline', 120, 'Home', 0, 0, 0, 0, 0, NULL, 0
                )
                """.trimIndent(),
            )
            sqlite.version = 5
        }
        val migrated = Room.databaseBuilder<WidgetDatabase>(context, name)
            .addMigrations(WidgetDatabase.MIGRATION_5_6)
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        try {
            val loaded = checkNotNull(RoomWidgetPlacementStore(migrated).get("home"))
            assertNull(loaded.hostAppKey)
            assertTrue(RoomWidgetPlacementStore(migrated).observePopupWidgets().first().isEmpty())
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }
}
