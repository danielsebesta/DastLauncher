package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape

/** A contact's monogram or a shortcut's first letter, round like an app icon, until real icons are loaded. */
@Composable
internal fun InitialIcon(text: String) {
    AppIconContainer(shape = AppIconShape.Circle) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text.trim().take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}
