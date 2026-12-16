package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Shapes

/**
 * The Material 3 shape scale, unchanged. Where each step is used:
 * - `small`: the on-wallpaper text scrim.
 * - `medium`: small plates inside a container (the empty state's scrim, a notification inside a popup, swatches).
 *   Cards of their own on the wallpaper (media, setup, inline banners) take [CornerRadius.SegmentedOuter] instead.
 * - `large`: the plate behind an icon drawn at full bleed, when the icon shape is the rounded square.
 * - `extraLarge`: bottom sheets (the component default).
 *
 * The expressive `MaterialShapes` are used only for app icon shapes and the rail's letter bubble; see
 * [dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape] and
 * [dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble].
 */
internal val DastShapes = Shapes()
