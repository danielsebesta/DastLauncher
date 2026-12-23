package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.NotificationPicture

@Composable
fun NotificationAvatar(
    picture: NotificationPicture?,
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = Sizes.NotificationAvatar,
) {
    val bitmap = rememberNotificationPicture(picture, size)
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Crossfade(
        targetState = bitmap,
        modifier = modifier.size(size).clip(LocalAppIconShape.current.toShape()).clearAndSetSemantics {},
        animationSpec = if (DastTheme.reducedMotion) snap() else effects,
        label = "notification avatar",
    ) { shown ->
        if (shown != null) {
            Image(
                bitmap = shown,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            InitialsAvatar(name, size)
        }
    }
}

@Composable
private fun InitialsAvatar(name: String, size: Dp) {
    val locale = LocalLocale.current.platformLocale
    val initials = remember(name, locale) { initialsOf(name, locale) }
    val (container, content) = MaterialTheme.colorScheme.avatarTones(name)
    Box(Modifier.fillMaxSize().background(container), contentAlignment = Alignment.Center) {
        if (initials.isEmpty()) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(size * GLYPH_SHARE),
                tint = content,
            )
        } else {
            Text(
                text = initials,
                color = content,
                fontSize = with(LocalDensity.current) { (size * INITIALS_SHARE).toSp() },
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

private fun ColorScheme.avatarTones(name: String): Pair<Color, Color> {
    val tones = listOf(
        primaryContainer to onPrimaryContainer,
        secondaryContainer to onSecondaryContainer,
        tertiaryContainer to onTertiaryContainer,
    )
    return tones[Math.floorMod(name.hashCode(), tones.size)]
}

private const val INITIALS_SHARE = 0.38f
private const val GLYPH_SHARE = 0.6f

@Preview
@Composable
private fun NotificationAvatarPreview() {
    DastLauncherTheme {
        NotificationAvatar(picture = null, name = "Alice Novak")
    }
}
