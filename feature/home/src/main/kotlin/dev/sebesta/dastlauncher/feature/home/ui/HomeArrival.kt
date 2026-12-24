package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.os.UserManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import androidx.core.util.Consumer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import dev.sebesta.dastlauncher.core.ui.launch.currentLaunchIcons
import dev.sebesta.dastlauncher.feature.home.returning.GestureNavContract
import dev.sebesta.dastlauncher.feature.home.returning.GestureProvider
import dev.sebesta.dastlauncher.feature.home.returning.HomeReturnMotion
import dev.sebesta.dastlauncher.feature.home.returning.IconSurface
import dev.sebesta.dastlauncher.feature.home.returning.LandingHome
import dev.sebesta.dastlauncher.feature.home.returning.ReturnLayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

@Composable
internal fun Modifier.homeArrival(
    column: HomeColumnState,
    scrim: ListScrim,
    layer: () -> ReturnLayer,
): Modifier {
    val activity = LocalActivity.current as? ComponentActivity ?: return this
    val icons = currentLaunchIcons() ?: return this
    val currentLayer by rememberUpdatedState(layer)
    val scope = rememberCoroutineScope()
    val motion = remember(activity, icons, column, scrim, scope) {
        homeReturnMotion(activity, icons, ColumnHome(column, scrim, icons, scope) { currentLayer() })
    }
    motion.reducedMotion = column.reducedMotion
    var arrivalSpec: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultSpatialSpec()
    var echoSpec = arrivalSpec
    ExpressiveMotion {
        arrivalSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
        echoSpec = MaterialTheme.motionScheme.fastSpatialSpec()
    }
    val currentArrivalSpec by rememberUpdatedState(arrivalSpec)
    val currentEchoSpec by rememberUpdatedState(echoSpec)
    val running = remember { arrayOfNulls<Job>(1) }
    fun play(block: suspend () -> Unit) {
        running[0]?.cancel()
        running[0] = scope.launch(start = CoroutineStart.UNDISPATCHED) { block() }
    }
    ContractEffect(activity) { contract -> play { motion.onContract(contract, currentArrivalSpec) } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { play { motion.onStopped(screenOff = activity.isScreenOff()) } }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (!motion.isLanding) play { motion.onResumed(currentArrivalSpec) }
    }
    LaunchedEffect(icons) {
        snapshotFlow { icons.echo.request }.filterNotNull().collectLatest { request ->
            if (!motion.reducedMotion) icons.echo.play(request, currentEchoSpec)
        }
    }
    return graphicsLayer {
        val scale = lerp(HomeTokens.ARRIVAL_SCALE_FROM, 1f, motion.arrival.value)
        scaleX = scale
        scaleY = scale
    }
}

@Composable
private fun ContractEffect(activity: ComponentActivity, onContract: (GestureNavContract) -> Unit) {
    val currentOnContract by rememberUpdatedState(onContract)
    DisposableEffect(activity) {
        val gestures = GestureProvider(activity)
        val listener = Consumer<Intent> { intent ->
            val contract = GestureNavContract.takeFrom(intent)
            val leavesAnApp = contract != null && contract.component != activity.componentName
            if (leavesAnApp && gestures.sent(intent)) currentOnContract(contract)
        }
        listener.accept(activity.intent)
        activity.addOnNewIntentListener(listener)
        onDispose { activity.removeOnNewIntentListener(listener) }
    }
}

private fun homeReturnMotion(
    activity: ComponentActivity,
    icons: LaunchIcons,
    home: LandingHome,
): HomeReturnMotion {
    val users = activity.getSystemService(Context.USER_SERVICE) as UserManager
    return HomeReturnMotion(icons, home, IconSurface(activity)) { contract ->
        users.getSerialNumberForUser(contract.user)
    }
}

private class ColumnHome(
    private val column: HomeColumnState,
    private val scrim: ListScrim,
    private val icons: LaunchIcons,
    private val scope: CoroutineScope,
    private val layerNow: () -> ReturnLayer,
) : LandingHome {
    override val layer: ReturnLayer get() = layerNow()

    override val isAtRest: Boolean get() = !column.listOpen && column.atRest && !icons.shows(IconPlace.Folder)

    override fun rest() {
        scope.launch(start = CoroutineStart.UNDISPATCHED) { scrim.close() }
        column.returnToRest(animated = false)
    }
}

private fun Context.isScreenOff(): Boolean =
    (getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isInteractive == false
