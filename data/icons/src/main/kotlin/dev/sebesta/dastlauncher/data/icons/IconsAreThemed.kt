package dev.sebesta.dastlauncher.data.icons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun iconsAreThemed(): Boolean {
    val loader = LocalAppIconLoader.current ?: return true
    val style by loader.shownStyle.collectAsState()
    return style == IconStyle.Monochrome
}
