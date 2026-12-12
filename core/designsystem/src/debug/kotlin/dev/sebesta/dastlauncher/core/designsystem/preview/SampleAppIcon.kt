package dev.sebesta.dastlauncher.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

/** A plain coloured square with a letter, standing in for a real app icon. */
@Composable
internal fun SampleAppIcon(color: Color, letter: String) {
    Box(modifier = Modifier.fillMaxSize().background(color), contentAlignment = Alignment.Center) {
        Text(text = letter, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

/** A single-layer icon as a legacy app draws it: a glyph in the middle of a transparent square. */
@Composable
internal fun SampleLegacyIcon(color: Color) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.fillMaxSize(LEGACY_GLYPH_FRACTION).clip(MaterialTheme.shapes.small).background(color))
    }
}

private const val LEGACY_GLYPH_FRACTION = 0.7f

internal val SampleIconColors = listOf(
    Color(0xFF3B7A57),
    Color(0xFFB5523B),
    Color(0xFF4A5FA8),
    Color(0xFF8A5AA6),
    Color(0xFFC08A1E),
)
