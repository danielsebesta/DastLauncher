package dev.sebesta.dastlauncher.feature.home.demo

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class HomeDemoTouch {
    var held by mutableStateOf(false)
    var count by mutableIntStateOf(0)
}
