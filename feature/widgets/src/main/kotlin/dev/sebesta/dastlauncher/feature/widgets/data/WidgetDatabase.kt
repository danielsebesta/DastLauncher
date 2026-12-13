package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

/** Widget placements. Widget content, previews and notification text are not stored. */
@Database(
    entities = [WidgetPlacementEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class WidgetDatabase : RoomDatabase() {
    abstract fun placements(): WidgetPlacementDao
}
