package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.runtime.Composable

/** One entry of the debug catalogue and of the screenshot tests. */
internal class ComponentSpecimen(
    val name: String,
    val content: @Composable () -> Unit,
) {
    override fun toString(): String = name
}
