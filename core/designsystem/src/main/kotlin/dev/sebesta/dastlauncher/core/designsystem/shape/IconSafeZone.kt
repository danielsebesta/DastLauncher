package dev.sebesta.dastlauncher.core.designsystem.shape

/**
 * How much of the icon tile a centred glyph's bounding box may span in [AppIconShape] before its corners
 * would be clipped by the shape or crowd its edge. The fraction caps the side of the square box, so a wide
 * or tall glyph is capped by its longer side and its corners stay inside the outline.
 *
 * The values are geometric, not tuned per icon: a circle of diameter 1 holds a centred square of side
 * 1/√2 ≈ 0.707, and the expressive outlines pinch further in places (a teardrop point, cookie scallops,
 * the arch crown), so they sit a little below the circle. [AppIconShape.System] is the device mask, which
 * the launcher cannot measure here, so it takes the circle value: every mask a device ships holds at least
 * the inscribed square of its own circle, and a glyph inside that square is never clipped.
 *
 * Optical normalisation targets well below these caps (about 60% of the tile); the cap only bites when a
 * person raises one icon's glyph size by hand.
 */
fun AppIconShape.glyphSafeZoneFraction(): Float = when (this) {
    AppIconShape.System -> CIRCLE_SAFE_ZONE
    AppIconShape.Circle -> CIRCLE_SAFE_ZONE
    AppIconShape.Squircle -> SQUIRCLE_SAFE_ZONE
    AppIconShape.RoundedSquare -> ROUNDED_SQUARE_SAFE_ZONE
    AppIconShape.Square -> SQUARE_SAFE_ZONE
    AppIconShape.Teardrop -> TEARDROP_SAFE_ZONE
    AppIconShape.Cookie4 -> COOKIE4_SAFE_ZONE
    AppIconShape.Cookie7 -> COOKIE7_SAFE_ZONE
    AppIconShape.Clover4 -> CLOVER4_SAFE_ZONE
    AppIconShape.Arch -> ARCH_SAFE_ZONE
    AppIconShape.SoftBurst -> SOFT_BURST_SAFE_ZONE
    AppIconShape.Pebble -> PEBBLE_SAFE_ZONE
}

private const val CIRCLE_SAFE_ZONE = 0.70f
private const val SQUIRCLE_SAFE_ZONE = 0.84f
private const val ROUNDED_SQUARE_SAFE_ZONE = 0.86f
private const val SQUARE_SAFE_ZONE = 0.92f
private const val TEARDROP_SAFE_ZONE = 0.66f
private const val COOKIE4_SAFE_ZONE = 0.68f
private const val COOKIE7_SAFE_ZONE = 0.70f
private const val CLOVER4_SAFE_ZONE = 0.68f
private const val ARCH_SAFE_ZONE = 0.70f
private const val SOFT_BURST_SAFE_ZONE = 0.68f
private const val PEBBLE_SAFE_ZONE = 0.68f
