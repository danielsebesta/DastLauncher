package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Stable
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection

/**
 * Whether content has scrolled under a [DastTopAppBar]. The page's scrolling container reports through
 * [nestedScrollConnection], and the bar takes its scrolled container colour while anything is under it, as
 * Material's small top app bar does. Material still marks the scroll behaviour experimental; the opt-in stays here.
 */
@Stable
class DastTopAppBarScroll
@OptIn(ExperimentalMaterial3Api::class)
internal constructor(
    internal val behavior: TopAppBarScrollBehavior,
) {
    @OptIn(ExperimentalMaterial3Api::class)
    val nestedScrollConnection: NestedScrollConnection get() = behavior.nestedScrollConnection
}
