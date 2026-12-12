package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.designsystem.R as DesignR

/** A stand-in icon until the host draws the real one. The badge marks work and private profiles. */
@Composable
internal fun LetterIcon(
    label: String,
    profile: ProfileKind,
    modifier: Modifier = Modifier,
) {
    val badge: (@Composable () -> Unit)? = when (profile) {
        ProfileKind.Personal -> null

        ProfileKind.Work, ProfileKind.Clone -> {
            { ProfileBadge(painter = painterResource(DesignR.drawable.designsystem_ic_work)) }
        }

        ProfileKind.Private -> {
            { ProfileBadge(painter = rememberVectorPainter(Icons.Filled.Lock)) }
        }
    }
    AppIconContainer(shape = AppIconShape.Circle, modifier = modifier, badge = badge) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.firstOrNull()?.uppercase().orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Preview
@Composable
private fun LetterIconPreview() {
    DastLauncherTheme {
        LetterIcon(label = "Maps", profile = ProfileKind.Work)
    }
}
