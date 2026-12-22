package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.runtime.Composable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun imeTargetInsets(): WindowInsets = WindowInsets.imeAnimationTarget
