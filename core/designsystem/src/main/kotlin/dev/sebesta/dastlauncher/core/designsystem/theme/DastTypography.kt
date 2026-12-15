package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import dev.sebesta.dastlauncher.core.designsystem.R
import java.io.File

/**
 * The Material 3 type scale in Allo, the bundled variable font (see the Allo entry in the root `NOTICE` and
 * `core/designsystem/licenses/allo-OFL.txt`). One variable file serves every role; the `FontVariation` axes pin
 * each role. Allo's axes: `wght` 100-900, `opsz` 9-32, `ROND` 0-100 (roundness; 90 is the roundest setting used).
 *
 * Where each style is used:
 * - `titleMedium`: app row labels.
 * - `bodyMedium`: notification preview lines.
 * - `labelLarge`: section headers.
 * - `labelSmall`: status tags on rows ("Paused", "New").
 * - `displaySmall`: the rail's letter bubble.
 * - `titleMedium`, `bodyMedium`: inline banners and empty states.
 * - The emphasized styles: the glance header only.
 *
 * Display and headline styles also carry `fontFeatureSettings = "tnum"` (tabular figures), which the clock and
 * the letter bubble need so digits do not change width while the time ticks or the rail moves.
 *
 * @param useSystemFont true keeps the platform font and its default weights instead of Allo.
 * @param fontSize the launcher's own text size; every style's size is multiplied by its scale (parity C7).
 * @param customFontFile the picked font file (parity C8); while set it wins over both bundled choices and keeps
 *   the role weights the Allo scale assigns.
 */
internal fun dastTypography(
    useSystemFont: Boolean,
    fontSize: FontSize = FontSize.Default,
    customFontFile: File? = null,
): Typography {
    val base = Typography().scaled(fontSize.scale)
    if (useSystemFont && customFontFile == null) {
        return base
    }
    val allo = Typography(
        displayLarge = base.displayLarge.allo(AlloDisplayFamily, FontWeight.SemiBold, tabular = true),
        displayMedium = base.displayMedium.allo(AlloDisplayFamily, FontWeight.SemiBold, tabular = true),
        displaySmall = base.displaySmall.allo(AlloDisplayFamily, FontWeight.SemiBold, tabular = true),
        displayLargeEmphasized = base.displayLargeEmphasized.allo(AlloDisplayFamily, FontWeight.SemiBold, true),
        displayMediumEmphasized = base.displayMediumEmphasized.allo(AlloDisplayFamily, FontWeight.SemiBold, true),
        displaySmallEmphasized = base.displaySmallEmphasized.allo(AlloDisplayFamily, FontWeight.SemiBold, true),
        headlineLarge = base.headlineLarge.allo(AlloDisplayFamily, FontWeight.SemiBold, tabular = true),
        headlineMedium = base.headlineMedium.allo(AlloDisplayFamily, FontWeight.SemiBold, tabular = true),
        headlineSmall = base.headlineSmall.allo(AlloDisplayFamily, FontWeight.SemiBold, tabular = true),
        headlineLargeEmphasized = base.headlineLargeEmphasized.allo(AlloDisplayFamily, FontWeight.SemiBold, true),
        headlineMediumEmphasized = base.headlineMediumEmphasized.allo(AlloDisplayFamily, FontWeight.SemiBold, true),
        headlineSmallEmphasized = base.headlineSmallEmphasized.allo(AlloDisplayFamily, FontWeight.SemiBold, true),
        titleLarge = base.titleLarge.allo(AlloLabelFamily, FontWeight.Medium),
        titleMedium = base.titleMedium.allo(AlloLabelFamily, FontWeight.Medium),
        titleSmall = base.titleSmall.allo(AlloLabelFamily, FontWeight.Medium),
        titleLargeEmphasized = base.titleLargeEmphasized.allo(AlloLabelFamily, FontWeight.Medium),
        titleMediumEmphasized = base.titleMediumEmphasized.allo(AlloLabelFamily, FontWeight.Medium),
        titleSmallEmphasized = base.titleSmallEmphasized.allo(AlloLabelFamily, FontWeight.Medium),
        labelLarge = base.labelLarge.allo(AlloLabelFamily, FontWeight.Medium),
        labelMedium = base.labelMedium.allo(AlloLabelFamily, FontWeight.Medium),
        labelSmall = base.labelSmall.allo(AlloLabelFamily, FontWeight.Medium),
        labelLargeEmphasized = base.labelLargeEmphasized.allo(AlloLabelFamily, FontWeight.Medium),
        labelMediumEmphasized = base.labelMediumEmphasized.allo(AlloLabelFamily, FontWeight.Medium),
        labelSmallEmphasized = base.labelSmallEmphasized.allo(AlloLabelFamily, FontWeight.Medium),
        bodyLarge = base.bodyLarge.allo(AlloBodyFamily, FontWeight.Normal),
        bodyMedium = base.bodyMedium.allo(AlloBodyFamily, FontWeight.Normal),
        bodySmall = base.bodySmall.allo(AlloBodyFamily, FontWeight.Normal),
        bodyLargeEmphasized = base.bodyLargeEmphasized.allo(AlloBodyFamily, FontWeight.Normal),
        bodyMediumEmphasized = base.bodyMediumEmphasized.allo(AlloBodyFamily, FontWeight.Normal),
        bodySmallEmphasized = base.bodySmallEmphasized.allo(AlloBodyFamily, FontWeight.Normal),
    )
    return if (customFontFile == null) {
        allo
    } else {
        allo.withFontFamily(FontFamily(Font(customFontFile)))
    }
}

private val AlloDisplayFamily = alloFamily(weight = 600f, opticalSize = 32f, roundness = 90f)
private val AlloBoldClockFamily = alloFamily(weight = 800f, opticalSize = 32f, roundness = 90f)
internal val glanceBoldClockFamily: FontFamily = AlloBoldClockFamily
private val AlloLabelFamily = alloFamily(weight = 500f, opticalSize = 14f, roundness = 50f)
private val AlloBodyFamily = alloFamily(weight = 400f, opticalSize = 14f, roundness = 50f)

@OptIn(ExperimentalTextApi::class)
private fun alloFamily(weight: Float, opticalSize: Float, roundness: Float): FontFamily = FontFamily(
    Font(
        R.font.allo,
        variationSettings = FontVariation.Settings(
            FontVariation.Setting("wght", weight),
            FontVariation.Setting("opsz", opticalSize),
            FontVariation.Setting("ROND", roundness),
        ),
    ),
)

private fun TextStyle.allo(fontFamily: FontFamily, weight: FontWeight, tabular: Boolean = false): TextStyle = copy(
    fontFamily = fontFamily,
    fontWeight = weight,
    fontFeatureSettings = if (tabular) "tnum" else fontFeatureSettings,
)

/** Every style in [fontFamily]; sizes, weights, letter spacing and the rest of each style are untouched. */
private fun Typography.withFontFamily(fontFamily: FontFamily): Typography {
    fun TextStyle.inFamily() = copy(fontFamily = fontFamily)
    return copy(
        displayLarge = displayLarge.inFamily(),
        displayMedium = displayMedium.inFamily(),
        displaySmall = displaySmall.inFamily(),
        displayLargeEmphasized = displayLargeEmphasized.inFamily(),
        displayMediumEmphasized = displayMediumEmphasized.inFamily(),
        displaySmallEmphasized = displaySmallEmphasized.inFamily(),
        headlineLarge = headlineLarge.inFamily(),
        headlineMedium = headlineMedium.inFamily(),
        headlineSmall = headlineSmall.inFamily(),
        headlineLargeEmphasized = headlineLargeEmphasized.inFamily(),
        headlineMediumEmphasized = headlineMediumEmphasized.inFamily(),
        headlineSmallEmphasized = headlineSmallEmphasized.inFamily(),
        titleLarge = titleLarge.inFamily(),
        titleMedium = titleMedium.inFamily(),
        titleSmall = titleSmall.inFamily(),
        titleLargeEmphasized = titleLargeEmphasized.inFamily(),
        titleMediumEmphasized = titleMediumEmphasized.inFamily(),
        titleSmallEmphasized = titleSmallEmphasized.inFamily(),
        bodyLarge = bodyLarge.inFamily(),
        bodyMedium = bodyMedium.inFamily(),
        bodySmall = bodySmall.inFamily(),
        bodyLargeEmphasized = bodyLargeEmphasized.inFamily(),
        bodyMediumEmphasized = bodyMediumEmphasized.inFamily(),
        bodySmallEmphasized = bodySmallEmphasized.inFamily(),
        labelLarge = labelLarge.inFamily(),
        labelMedium = labelMedium.inFamily(),
        labelSmall = labelSmall.inFamily(),
        labelLargeEmphasized = labelLargeEmphasized.inFamily(),
        labelMediumEmphasized = labelMediumEmphasized.inFamily(),
        labelSmallEmphasized = labelSmallEmphasized.inFamily(),
    )
}
