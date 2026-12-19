package dev.sebesta.dastlauncher.core.designsystem.shape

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
