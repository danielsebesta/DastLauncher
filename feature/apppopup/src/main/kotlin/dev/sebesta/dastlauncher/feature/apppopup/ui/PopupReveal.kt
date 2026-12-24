package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.apppopup.logic.popupBackGrowth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

@Stable
internal class PopupReveal(
    initialVisible: Boolean,
    initialReducedMotion: Boolean,
    private val fadesAtRow: Boolean,
    private val staysUntilExit: Boolean,
    private val scope: CoroutineScope,
    private val onClose: () -> Unit,
    private val onExit: () -> Unit,
) {
    var reducedMotion: Boolean = initialReducedMotion
    lateinit var growSpec: FiniteAnimationSpec<Float>
    lateinit var foldSpec: FiniteAnimationSpec<Float>
    lateinit var fadeSpec: FiniteAnimationSpec<Float>

    private val shown = Animatable(if (initialVisible && initialReducedMotion) 1f else 0f)
    private var closing by mutableStateOf(false)

    val isClosing: Boolean
        get() = closing

    val progress: Float
        get() = shown.value

    val growth: Float
        get() = if (reducedMotion) 1f else shown.value

    val settled: Float
        get() = if (reducedMotion) 1f else ((shown.value - FADE_SHARE) / (1f - FADE_SHARE)).coerceIn(0f, 1f)

    val opacity: Float
        get() = when {
            reducedMotion -> shown.value.coerceIn(0f, 1f)
            fadesAtRow -> (shown.value / FADE_SHARE).coerceIn(0f, 1f)
            else -> 1f
        }

    suspend fun syncVisibility(visible: Boolean) {
        val instant = reducedMotion || coroutineContext.motionDurationScale() <= 0f
        if (visible) {
            closing = false
            if (instant) shown.snapTo(1f) else shown.animateTo(1f, growSpec)
        } else {
            if (shown.value > 0f) {
                closing = true
                val spec = if (reducedMotion) fadeSpec else foldSpec
                if (instant) shown.snapTo(0f) else shown.animateTo(0f, spec)
            }
            onExit()
        }
    }

    fun close() {
        if (closing) return
        closing = true
        if (staysUntilExit) {
            onClose()
            return
        }
        scope.launch {
            val instant = reducedMotion || coroutineContext.motionDurationScale() <= 0f
            val spec = if (reducedMotion) fadeSpec else foldSpec
            if (instant) shown.snapTo(0f) else shown.animateTo(0f, spec)
            onClose()
            onExit()
        }
    }

    suspend fun follow(backProgress: Float) {
        shown.snapTo(popupBackGrowth(backProgress, reducedMotion))
    }

    fun restore() {
        scope.launch {
            val instant = reducedMotion || coroutineContext.motionDurationScale() <= 0f
            if (instant) shown.snapTo(1f) else shown.animateTo(1f, growSpec)
        }
    }
}

private const val FADE_SHARE = 0.2f

@Composable
internal fun rememberPopupReveal(
    onClose: () -> Unit,
    visible: Boolean = true,
    onExit: () -> Unit = {},
    quick: Boolean = false,
    staysUntilExit: Boolean = false,
): PopupReveal {
    val reducedMotion = DastTheme.reducedMotion
    val scope = rememberCoroutineScope()
    val spring = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val growSpec = if (quick) MaterialTheme.motionScheme.fastEffectsSpec<Float>() else spring
    val currentOnClosed by rememberUpdatedState(onClose)
    val currentOnExit by rememberUpdatedState(onExit)
    val reveal = remember {
        PopupReveal(
            initialVisible = visible,
            initialReducedMotion = reducedMotion,
            fadesAtRow = quick,
            staysUntilExit = staysUntilExit,
            scope = scope,
            onClose = { currentOnClosed() },
            onExit = { currentOnExit() },
        )
    }
    reveal.reducedMotion = reducedMotion
    reveal.growSpec = growSpec
    reveal.foldSpec = if (quick) fadeSpec else spring
    reveal.fadeSpec = fadeSpec
    LaunchedEffect(reveal, visible) { reveal.syncVisibility(visible) }
    PredictiveBackHandler(enabled = visible && !reveal.isClosing) { backEvents ->
        try {
            backEvents.collect { reveal.follow(it.progress) }
            reveal.close()
        } catch (cancelled: CancellationException) {
            reveal.restore()
            throw cancelled
        }
    }
    return reveal
}
