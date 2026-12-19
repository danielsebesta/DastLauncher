package dev.sebesta.dastlauncher.feature.glance.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Light", widthDp = 360, heightDp = 200, showBackground = true)
@Preview(
    name = "Dark",
    widthDp = 360,
    heightDp = 200,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
@Preview(name = "200 % font", widthDp = 360, heightDp = 200, showBackground = true, fontScale = 2f)
@Preview(name = "Right to left", widthDp = 360, heightDp = 200, showBackground = true, locale = "ar")
internal annotation class PreviewGlanceConditions
