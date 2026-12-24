package dev.sebesta.dastlauncher.feature.settings.modes

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun rememberWallpaperPicker(onChoose: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { picture ->
        if (picture != null && context.keepReadable(picture)) onChoose(picture.toString())
    }
    return remember(picker) { { picker.launch(PickVisualMediaRequest(ImageOnly)) } }
}

private fun Context.keepReadable(picture: Uri): Boolean = try {
    contentResolver.takePersistableUriPermission(picture, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    true
} catch (_: SecurityException) {
    false
}
