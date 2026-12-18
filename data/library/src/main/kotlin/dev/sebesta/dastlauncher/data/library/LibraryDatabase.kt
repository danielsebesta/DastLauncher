package dev.sebesta.dastlauncher.data.library

import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Favourite order, folders, custom labels, hidden level and popup content.
 * Notification text and widget ids are not stored.
 */
@Database(
    entities = [
        FavouriteSlotEntity::class,
        FolderEntity::class,
        FolderMemberEntity::class,
        CustomLabelEntity::class,
        HiddenLevelEntity::class,
        PopupContentEntity::class,
        ListedShortcutEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
internal abstract class LibraryDatabase : RoomDatabase() {
    abstract fun favouriteDao(): FavouriteDao

    abstract fun folderDao(): FolderDao

    abstract fun customisationDao(): CustomisationDao

    abstract fun listedShortcutDao(): ListedShortcutDao

    companion object {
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
