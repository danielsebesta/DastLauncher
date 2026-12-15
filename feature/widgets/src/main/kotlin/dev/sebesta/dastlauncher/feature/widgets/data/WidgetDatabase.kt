package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/** Widget placements. Widget content, previews and notification text are not stored. */
@Database(
    entities = [WidgetPlacementEntity::class, WidgetStackEntity::class],
    version = 6,
    exportSchema = true,
)
internal abstract class WidgetDatabase : RoomDatabase() {
    abstract fun placements(): WidgetPlacementDao

    abstract fun stacks(): WidgetStackDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE widget_placements ADD COLUMN fullWidth INTEGER NOT NULL DEFAULT 0",
                )
                connection.execSQL(
                    "ALTER TABLE widget_placements ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0",
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE widget_placements ADD COLUMN fillsScreen INTEGER NOT NULL DEFAULT 0",
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE widget_placements ADD COLUMN replacesClock INTEGER NOT NULL DEFAULT 0",
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE widget_placements ADD COLUMN stackId TEXT",
                )
                connection.execSQL(
                    "ALTER TABLE widget_placements ADD COLUMN stackOrder INTEGER NOT NULL DEFAULT 0",
                )
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `widget_stacks` (
                        `stackId` TEXT NOT NULL,
                        `surface` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL DEFAULT 0,
                        `selectedPage` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`stackId`)
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE widget_placements ADD COLUMN hostAppKey TEXT")
            }
        }
    }
}
