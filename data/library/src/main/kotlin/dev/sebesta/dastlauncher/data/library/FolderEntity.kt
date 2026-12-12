package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "folder")
internal data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)
