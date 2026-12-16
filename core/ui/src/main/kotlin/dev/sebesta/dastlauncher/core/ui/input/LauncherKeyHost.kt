package dev.sebesta.dastlauncher.core.ui.input

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

/**
 * Where the launcher's keys end up when no focused element took them (accessibility-input spec, rule 3). Compose only
 * delivers a key to the focus owner and its ancestors, so with nothing focused, which is the usual state of a screen
 * nobody has Tabbed into yet, a surface cannot see Start or Page Down from a modifier of its own. The activity
 * forwards every such key here, and the surface that is showing answers it.
 *
 * Handlers form a stack: the one registered last answers first, so a screen opened over another takes the keys, and
 * the one under it gets them back when it closes.
 */
class LauncherKeyHost {
    private val handlers = mutableListOf<(LauncherKeyAction) -> Boolean>()

    /** Registers [handler] on top of the stack; call the result to remove it. */
    fun register(handler: (LauncherKeyAction) -> Boolean): () -> Unit {
        handlers += handler
        return { handlers.remove(handler) }
    }

    /** Offers [action] to the handlers, newest first; true when one of them took it. */
    fun dispatch(action: LauncherKeyAction): Boolean = handlers.asReversed().toList().any { it(action) }
}

/** Implemented by the activity that owns a [LauncherKeyHost]; surfaces find it through the composition's activity. */
interface LauncherKeyHostOwner {
    val keyHost: LauncherKeyHost
}

/** The key host of the activity this composition is in, or null where there is none, as in a preview or a test. */
@Composable
fun currentLauncherKeyHost(): LauncherKeyHost? = (LocalActivity.current as? LauncherKeyHostOwner)?.keyHost

/**
 * Answers launcher keys no focused element took, while this is in the composition and [enabled]. Return true from
 * [handler] to take the key; false lets the next handler down the stack, or the activity, have it.
 */
@Composable
fun LauncherKeyHandler(
    enabled: Boolean = true,
    host: LauncherKeyHost? = currentLauncherKeyHost(),
    handler: (LauncherKeyAction) -> Boolean,
) {
    val currentHandler by rememberUpdatedState(handler)
    DisposableEffect(host, enabled) {
        val unregister = if (enabled) host?.register { action -> currentHandler(action) } else null
        onDispose { unregister?.invoke() }
    }
}
