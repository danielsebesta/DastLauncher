package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberFollowThenSettle

@Composable
internal fun settledTravel(travel: () -> Float): State<Float> =
    rememberFollowThenSettle(MaterialTheme.motionScheme.fastEffectsSpec(), travel)
