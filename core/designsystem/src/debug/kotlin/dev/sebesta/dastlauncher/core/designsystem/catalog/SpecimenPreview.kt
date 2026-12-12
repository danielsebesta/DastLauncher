package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewTheme

/** A specimen inside [PreviewTheme], stacked as the catalogue and the screenshot tests show it. */
@Composable
internal fun SpecimenPreview(content: @Composable () -> Unit) {
    PreviewTheme {
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}
