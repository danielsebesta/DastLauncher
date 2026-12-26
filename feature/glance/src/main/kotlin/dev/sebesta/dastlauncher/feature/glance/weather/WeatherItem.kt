package dev.sebesta.dastlauncher.feature.glance.weather

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Dehaze
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.WeatherCondition
import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import dev.sebesta.dastlauncher.feature.glance.GLANCE_MAX_LINES
import dev.sebesta.dastlauncher.feature.glance.GlanceItem
import dev.sebesta.dastlauncher.feature.glance.R
import dev.sebesta.dastlauncher.feature.glance.glanceTap

@Composable
internal fun WeatherItem(
    snapshot: WeatherSnapshot,
    unit: WeatherUnit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val temperature = temperatureText(snapshot.temperatureC, unit)
    val condition = stringResource(snapshot.condition.labelRes())
    val place = snapshot.locationLabel
    val spoken = if (place == null) {
        stringResource(R.string.glance_weather_spoken, temperature, condition)
    } else {
        stringResource(R.string.glance_weather_spoken_place, temperature, condition, place)
    }
    GlanceItem(
        tap = glanceTap(stringResource(R.string.glance_action_open_weather), onClick, onLongClick),
        modifier = modifier,
        icon = rememberVectorPainter(snapshot.condition.icon()),
        description = spoken,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = stringResource(R.string.glance_weather_chip, temperature),
                modifier = Modifier.clearAndSetSemantics {},
                style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.bodyLarge),
                color = DastTheme.onWallpaperColors.onWallpaperVariant,
                maxLines = GLANCE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun WeatherCondition.icon(): ImageVector = when (this) {
    WeatherCondition.Clear -> Icons.Outlined.WbSunny
    WeatherCondition.Cloudy -> Icons.Outlined.Cloud
    WeatherCondition.Rain -> Icons.Outlined.Umbrella
    WeatherCondition.Snow -> Icons.Outlined.AcUnit
    WeatherCondition.Storm -> Icons.Outlined.Thunderstorm
    WeatherCondition.Fog -> Icons.Outlined.Dehaze
}

internal fun WeatherCondition.labelRes(): Int = when (this) {
    WeatherCondition.Clear -> R.string.glance_weather_clear
    WeatherCondition.Cloudy -> R.string.glance_weather_cloudy
    WeatherCondition.Rain -> R.string.glance_weather_rain
    WeatherCondition.Snow -> R.string.glance_weather_snow
    WeatherCondition.Storm -> R.string.glance_weather_storm
    WeatherCondition.Fog -> R.string.glance_weather_fog
}

@Preview
@Composable
private fun WeatherItemPreview() {
    DastLauncherTheme {
        WeatherItem(
            snapshot = WeatherSnapshot(
                timestampEpochMs = 0L,
                temperatureC = 8.0,
                condition = WeatherCondition.Rain,
                locationLabel = "Klatovy",
                tempMinC = 4.0,
                tempMaxC = 10.0,
                precipProbabilityPercent = 80,
            ),
            unit = WeatherUnit.Celsius,
            onClick = {},
            onLongClick = {},
        )
    }
}
