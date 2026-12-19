package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Immutable

@Immutable
internal data class WebPrivacyPrompt(
    val engineId: String,
    val text: String,
    val url: String?,
) {
    override fun toString(): String = "WebPrivacyPrompt(engineId=$engineId)"
}
