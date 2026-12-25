package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.feature.home.ui.HomeTokens

fun Modifier.homeMessagePlacement(): Modifier = safeDrawingPadding()
    .padding(bottom = HomeTokens.ActionButtonSize + HomeTokens.ActionButtonBottomMargin)
