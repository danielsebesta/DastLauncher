package dev.sebesta.dastlauncher.home

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.sebesta.dastlauncher.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.home.ui.LocalBuildMark

const val BUILD_MARK_OFF_ALIAS = "dev.sebesta.dastlauncher.BuildMarkOff"

@Composable
internal fun BuildMarked(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var mark by remember { mutableStateOf<Color?>(null) }
    LifecycleResumeEffect(context) {
        mark = context.buildMark()
        onPauseOrDispose {}
    }
    CompositionLocalProvider(LocalBuildMark provides mark.takeUnless { DastTheme.monochrome }, content = content)
}

private fun Context.buildMark(): Color? {
    val argb = getColor(R.color.build_mark)
    if (argb == 0) return null
    val off = packageManager.getComponentEnabledSetting(ComponentName(packageName, BUILD_MARK_OFF_ALIAS))
    return if (off == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) null else Color(argb)
}
