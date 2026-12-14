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
            .addMigrations(WidgetDatabase.MIGRATION_1_2)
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

            store.setFullWidth("legacy-1", true)
            assertEquals(true, store.get("legacy-1")?.fullWidth)
        } finally {
            migrated.close()
        }
    }
}
