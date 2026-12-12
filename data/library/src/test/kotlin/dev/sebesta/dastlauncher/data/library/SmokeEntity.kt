package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class SmokeEntity(
    @PrimaryKey val id: Long,
    val label: String,
)
