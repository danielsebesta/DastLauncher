package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.runtime.Composable

internal class ComponentSpecimen(
    val name: String,
    val content: @Composable () -> Unit,
) {
    override fun toString(): String = name
}
