package dev.sebesta.dastlauncher.data.library

import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@Database(
    entities = [
        FavouriteSlotEntity::class,
        FolderEntity::class,
        FolderMemberEntity::class,
        CustomLabelEntity::class,
        HiddenLevelEntity::class,
        PopupContentEntity::class,
        ListedShortcutEntity::class,
        ModeEntity::class,
        ModeEntryEntity::class,
    ],
    version = 8,
    exportSchema = true,
)
internal abstract class LibraryDatabase : RoomDatabase() {
    abstract fun favouriteDao(): FavouriteDao

    abstract fun folderDao(): FolderDao

    abstract fun customisationDao(): CustomisationDao

    abstract fun listedShortcutDao(): ListedShortcutDao

    abstract fun modeDao(): ModeDao

    companion object {
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `mode` ADD COLUMN `monochrome` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE mode_focus (
                        id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, position INTEGER NOT NULL,
                        wallpaperRef TEXT, scheduleDays TEXT, scheduleStartMinute INTEGER, scheduleEndMinute INTEGER,
                        nfcTagId TEXT, followsDoNotDisturb INTEGER NOT NULL DEFAULT 0, background TEXT
                    )
                    """.trimIndent(),
                )
                connection.execSQL(
                    """
                    INSERT INTO mode_focus (
                        id, name, position, scheduleDays, scheduleStartMinute, scheduleEndMinute,
                        nfcTagId, followsDoNotDisturb
                    )
                    SELECT id, name, position, scheduleDays, scheduleStartMinute, scheduleEndMinute,
                        nfcTagId, followsDoNotDisturb FROM mode
                    """.trimIndent(),
                )
                connection.execSQL("DROP TABLE mode")
                connection.execSQL("ALTER TABLE mode_focus RENAME TO mode")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `mode` ADD COLUMN `onHeadphones` INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE `mode` ADD COLUMN `onCharging` INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE `mode` ADD COLUMN `bluetoothKey` TEXT")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `mode` ADD COLUMN `followsDoNotDisturb` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mode` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,
                        `wallpaperRef` TEXT,
                        `scheduleDays` TEXT,
                        `scheduleStartMinute` INTEGER,
                        `scheduleEndMinute` INTEGER,
                        `nfcTagId` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mode_entry` (
                        `modeId` TEXT NOT NULL,
                        `list` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,
                        `packageName` TEXT NOT NULL,
                        `activityName` TEXT NOT NULL,
                        `profile` TEXT NOT NULL,
                        PRIMARY KEY(`modeId`, `list`, `position`)
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `listed_shortcut` (
                        `identity` TEXT NOT NULL,
                        `packageName` TEXT NOT NULL,
                        `shortcutId` TEXT NOT NULL,
                        `profile` TEXT NOT NULL,
                        PRIMARY KEY(`identity`)
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `popup_content` (
                        `identity` TEXT NOT NULL,
                        `packageName` TEXT NOT NULL,
                        `activityClass` TEXT NOT NULL,
                        `profile` TEXT NOT NULL,
                        `hidden` TEXT NOT NULL,
                        PRIMARY KEY(`identity`)
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
