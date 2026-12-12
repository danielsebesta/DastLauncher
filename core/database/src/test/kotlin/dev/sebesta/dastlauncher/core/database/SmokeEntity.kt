package dev.sebesta.dastlauncher.core.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class SmokeEntity(
    @PrimaryKey val id: Long,
    val label: String,
)
