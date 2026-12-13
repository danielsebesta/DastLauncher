package dev.sebesta.dastlauncher.feature.settings.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** The conditions a screen is checked in: light, dark, 200 % font scale and right to left. */
@Preview(name = "Light", widthDp = PREVIEW_WIDTH_DP, heightDp = PREVIEW_HEIGHT_DP, showBackground = true)
@Preview(
    name = "Dark",
    widthDp = PREVIEW_WIDTH_DP,
    heightDp = PREVIEW_HEIGHT_DP,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
@Preview(
    name = "200 % font",
    widthDp = PREVIEW_WIDTH_DP,
    heightDp = PREVIEW_HEIGHT_DP,
    showBackground = true,
    fontScale = 2f,
)
@Preview(
    name = "Right to left",
    widthDp = PREVIEW_WIDTH_DP,
    heightDp = PREVIEW_HEIGHT_DP,
    showBackground = true,
    locale = "ar",
)
internal annotation class PreviewSettingsConditions

private const val PREVIEW_WIDTH_DP = 360
private const val PREVIEW_HEIGHT_DP = 640
