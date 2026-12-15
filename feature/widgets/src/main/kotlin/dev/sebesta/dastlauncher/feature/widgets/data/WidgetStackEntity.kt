package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** One row per widget stack. Member order and membership live on `widget_placements.stackId`. */
@Entity(tableName = "widget_stacks")
internal data class WidgetStackEntity(
    @PrimaryKey val stackId: String,
    val surface: String,
    @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
    @ColumnInfo(defaultValue = "0") val selectedPage: Int = 0,
)
