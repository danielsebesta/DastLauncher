package dev.sebesta.dastlauncher.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The theme every DastLauncher screen draws in, following the stored appearance settings and font choice: a theme,
 * black background, font or dynamic-colour change applies while a screen is open (settings spec rule 26).
 */
@Composable
fun AppTheme(viewModel: AppThemeViewModel = hiltViewModel(), content: @Composable () -> Unit) {
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val useSystemFont by viewModel.useSystemFont.collectAsStateWithLifecycle()
    AppearanceTheme(appearance = appearance, useSystemFont = useSystemFont, content = content)
}
