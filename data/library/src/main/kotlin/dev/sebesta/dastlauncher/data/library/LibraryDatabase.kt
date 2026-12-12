package dev.sebesta.dastlauncher.data.library

import androidx.room3.Database
import androidx.room3.RoomDatabase

/** Favourite order, folders, custom labels and hidden level. Notification text and widget ids are not stored. */
@Database(
    entities = [
        FavouriteSlotEntity::class,
        FolderEntity::class,
        FolderMemberEntity::class,
        CustomLabelEntity::class,
        HiddenLevelEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
internal abstract class LibraryDatabase : RoomDatabase() {
    abstract fun favouriteDao(): FavouriteDao

    abstract fun folderDao(): FolderDao

    abstract fun customisationDao(): CustomisationDao
}
