package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
internal fun OncePerRequest(requests: Int, onRequest: () -> Unit) {
    val currentOnRequest by rememberUpdatedState(onRequest)
    var served by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(requests) {
        if (requests == served) return@LaunchedEffect
        served = requests
        if (requests > 0) currentOnRequest()
    }
}
