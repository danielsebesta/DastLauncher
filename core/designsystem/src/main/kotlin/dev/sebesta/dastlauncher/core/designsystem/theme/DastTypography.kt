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
 * The Material 3 type scale, retuned for the bundled faces by [forBundledFont], in one of the two bundled variable
 * fonts (see the Allo and Plus Jakarta Sans entries in the root `NOTICE`, and `core/designsystem/licenses/`). One
 * variable file per font serves every role; the
 * `FontVariation` axes pin each role. Allo's axes: `wght` 100-900, `opsz` 9-32, `ROND` 0-100 (roundness; 90 is the
 * roundest setting used). Plus Jakarta Sans has one axis, `wght` 200-800.
 *
 * Where each style is used:
 * - `titleMedium`: app row labels.
 * - `bodyMedium`: notification preview lines.
 * - `labelLarge`: section headers.
 * - `labelSmall`: status tags on rows ("Paused", "New").
 * - `displaySmall`: the rail's letter bubble.
 * - `titleMedium`, `bodyMedium`: inline banners and empty states.
 * - `headlineSmall`: dialog titles and routine page headings, in the label face like the page titles.
 * - `headlineLarge`: the onboarding headings, in the display face.
 * - The emphasized styles: the glance header only.
 *
 * Display and headline styles also carry `fontFeatureSettings = "tnum"` (tabular figures), which the clock and
 * the letter bubble need so digits do not change width while the time ticks or the rail moves.
 *
 * @param font the family to draw in: a bundled one, or [LauncherFont.System] for the platform type.
 * @param fontSize the launcher's own text size; every style's size is multiplied by its scale (parity C7).
 * @param customFontFile the picked font file (parity C8); while set it wins over both bundled choices and keeps
 *   the role weights the bundled scale assigns.
 */
internal fun dastTypography(
    font: LauncherFont,
    fontSize: FontSize = FontSize.Default,
    customFontFile: File? = null,
): Typography {
    if (font == LauncherFont.System && customFontFile == null) {
        return Typography().scaled(fontSize.scale)
    }
    val base = Typography().forBundledFont().scaled(fontSize.scale)
    val roles = when (font) {
        LauncherFont.PlusJakartaSans -> PlusJakartaFamilies

        // The platform font only reaches a bundled scale when a picked file replaced the family.
        LauncherFont.Allo, LauncherFont.System -> AlloFamilies
    }
    val bundled = Typography(
        displayLarge = base.displayLarge.role(roles.display, FontWeight.SemiBold, tabular = true),
        displayMedium = base.displayMedium.role(roles.display, FontWeight.SemiBold, tabular = true),
        displaySmall = base.displaySmall.role(roles.display, FontWeight.SemiBold, tabular = true),
        displayLargeEmphasized = base.displayLargeEmphasized.role(roles.display, FontWeight.SemiBold, true),
        displayMediumEmphasized = base.displayMediumEmphasized.role(roles.display, FontWeight.SemiBold, true),
        displaySmallEmphasized = base.displaySmallEmphasized.role(roles.display, FontWeight.SemiBold, true),
        headlineLarge = base.headlineLarge.role(roles.display, FontWeight.SemiBold, tabular = true),
        headlineMedium = base.headlineMedium.role(roles.display, FontWeight.SemiBold, tabular = true),
        // A dialog's title (the component default) and a routine page's heading: the page title's calm face, so a
        // dialog never reads louder than the screen it opens from. The larger headlines stay the onboarding's moment.
        headlineSmall = base.headlineSmall.role(roles.label, FontWeight.Medium, tabular = true),
        headlineLargeEmphasized = base.headlineLargeEmphasized.role(roles.display, FontWeight.SemiBold, true),
        headlineMediumEmphasized = base.headlineMediumEmphasized.role(roles.display, FontWeight.SemiBold, true),
        headlineSmallEmphasized = base.headlineSmallEmphasized.role(roles.display, FontWeight.SemiBold, true),
        titleLarge = base.titleLarge.role(roles.label, FontWeight.Medium),
        titleMedium = base.titleMedium.role(roles.label, FontWeight.Medium),
        titleSmall = base.titleSmall.role(roles.label, FontWeight.Medium),
        titleLargeEmphasized = base.titleLargeEmphasized.role(roles.label, FontWeight.Medium),
        titleMediumEmphasized = base.titleMediumEmphasized.role(roles.label, FontWeight.Medium),
        titleSmallEmphasized = base.titleSmallEmphasized.role(roles.label, FontWeight.Medium),
        labelLarge = base.labelLarge.role(roles.label, FontWeight.Medium),
        labelMedium = base.labelMedium.role(roles.label, FontWeight.Medium),
        labelSmall = base.labelSmall.role(roles.label, FontWeight.Medium),
        labelLargeEmphasized = base.labelLargeEmphasized.role(roles.label, FontWeight.Medium),
        labelMediumEmphasized = base.labelMediumEmphasized.role(roles.label, FontWeight.Medium),
        labelSmallEmphasized = base.labelSmallEmphasized.role(roles.label, FontWeight.Medium),
        bodyLarge = base.bodyLarge.role(roles.body, FontWeight.Normal),
        bodyMedium = base.bodyMedium.role(roles.body, FontWeight.Normal),
        bodySmall = base.bodySmall.role(roles.body, FontWeight.Normal),
        bodyLargeEmphasized = base.bodyLargeEmphasized.role(roles.body, FontWeight.Normal),
        bodyMediumEmphasized = base.bodyMediumEmphasized.role(roles.body, FontWeight.Normal),
        bodySmallEmphasized = base.bodySmallEmphasized.role(roles.body, FontWeight.Normal),
    )
    return if (customFontFile == null) {
        bundled
    } else {
        bundled.withFontFamily(FontFamily(Font(customFontFile)))
    }
}

/** The four role faces of one bundled font: the display face, the heavy glance clock, the label and the body face. */
private class RoleFamilies(
    val display: FontFamily,
    val clock: FontFamily,
    val label: FontFamily,
    val body: FontFamily,
)

private val AlloFamilies = RoleFamilies(
    display = alloFamily(weight = 600f, opticalSize = 32f, roundness = 90f),
    clock = alloFamily(weight = 800f, opticalSize = 32f, roundness = 90f),
    label = alloFamily(weight = 500f, opticalSize = 14f, roundness = 50f),
    body = alloFamily(weight = 400f, opticalSize = 14f, roundness = 50f),
)

private val PlusJakartaFamilies = RoleFamilies(
    display = plusJakartaSansFamily(weight = 600f),
    clock = plusJakartaSansFamily(weight = 800f),
    label = plusJakartaSansFamily(weight = 500f),
    body = plusJakartaSansFamily(weight = 400f),
)

/**
 * The heavy face the two-line glance clock draws in, so the clock follows a font change without a row of its own;
 * the platform choice asks for the default family's, as it has no face of its own here.
 */
internal val glanceBoldClockFamily: FontFamily
    get() = when (LauncherFontState.font) {
        LauncherFont.PlusJakartaSans -> PlusJakartaFamilies.clock
        LauncherFont.Allo, LauncherFont.System -> AlloFamilies.clock
    }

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

@OptIn(ExperimentalTextApi::class)
private fun plusJakartaSansFamily(weight: Float): FontFamily = FontFamily(
    Font(
        R.font.plus_jakarta_sans,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", weight)),
    ),
)

private fun TextStyle.role(fontFamily: FontFamily, weight: FontWeight, tabular: Boolean = false): TextStyle = copy(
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
