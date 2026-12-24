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

internal class RoleFamilies(
    val display: FontFamily,
    val clock: FontFamily,
    val label: FontFamily,
    val body: FontFamily,
)

internal val AlloFamilies = RoleFamilies(
    display = alloFamily(weight = 600f, opticalSize = 32f, roundness = 90f),
    clock = alloFamily(weight = 800f, opticalSize = 32f, roundness = 90f),
    label = alloFamily(weight = 500f, opticalSize = 14f, roundness = 50f),
    body = alloFamily(weight = 400f, opticalSize = 14f, roundness = 50f),
)

internal val PlusJakartaFamilies = RoleFamilies(
    display = plusJakartaSansFamily(weight = 600f),
    clock = plusJakartaSansFamily(weight = 800f),
    label = plusJakartaSansFamily(weight = 500f),
    body = plusJakartaSansFamily(weight = 400f),
)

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
