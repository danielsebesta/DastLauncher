package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer

@Composable
internal fun InitialIcon(text: String, modifier: Modifier = Modifier) {
    AppIconContainer(modifier) {
        InitialIconContent(text)
    }
}

@Composable
internal fun InitialIconContent(text: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.trim().take(1).uppercase(LocalLocale.current.platformLocale),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}
