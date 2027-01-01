package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.ui.MotionDurationScale
import kotlin.coroutines.CoroutineContext

fun CoroutineContext.motionDurationScale(): Float = this[MotionDurationScale]?.scaleFactor ?: 1f
