package dev.sebesta.dastlauncher.core.designsystem.shape

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource

@Composable
fun systemWidgetShape(): Shape = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    RoundedCornerShape(dimensionResource(android.R.dimen.system_app_widget_background_radius))
} else {
    MaterialTheme.shapes.large
}
