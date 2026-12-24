package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.runtime.Immutable
import androidx.compose.ui.semantics.CustomAccessibilityAction

@Immutable
class RailSpeech(val name: String, val state: String, val actions: List<CustomAccessibilityAction>)
