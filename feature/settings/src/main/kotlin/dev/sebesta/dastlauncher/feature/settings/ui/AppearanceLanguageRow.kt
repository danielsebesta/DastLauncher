package dev.sebesta.dastlauncher.feature.settings.ui

import android.app.LocaleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun AppearanceLanguageRow(enabled: Boolean) {
    val context = LocalContext.current
    val supported = languageSettingsSupported(Build.VERSION.SDK_INT)
    val summary = if (supported) currentLanguageName() else stringResource(R.string.settings_language_system_summary)
    SettingsNavigationRow(
        title = stringResource(R.string.settings_language_title),
        summary = summary,
        onClick = {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.startActivity(languageSettingsIntent(context.packageName))
                }
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, R.string.settings_language_unavailable, Toast.LENGTH_SHORT).show()
            }
        },
        enabled = enabled && supported,
    )
}

@Composable
internal fun currentLanguageName(): String {
    val locale = applicationLocale(LocalContext.current) ?: LocalConfiguration.current.locales[0]
    return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun languageSettingsIntent(packageName: String): Intent =
    Intent(Settings.ACTION_APP_LOCALE_SETTINGS, "package:$packageName".toUri())

internal fun languageSettingsSupported(sdkInt: Int): Boolean = sdkInt >= Build.VERSION_CODES.TIRAMISU

private fun applicationLocale(context: Context) =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.getSystemService(LocaleManager::class.java).applicationLocales[0]
    } else {
        null
    }
