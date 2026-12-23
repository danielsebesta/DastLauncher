package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.model.NotificationPicture

@Composable
fun rememberNotificationPicture(picture: NotificationPicture?, size: Dp): ImageBitmap? {
    val loader = LocalNotificationPictureLoader.current
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val cached = remember(picture, sizePx, loader) { picture?.let { loader?.cached(it, sizePx) } }
    var latest by remember(picture?.notificationKey, picture?.kind) { mutableStateOf(cached) }
    LaunchedEffect(picture, sizePx, loader) {
        val loaded = picture?.let { loader?.load(it, sizePx) }
        if (loaded != null) latest = loaded
    }
    return cached ?: latest
}
