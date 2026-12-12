package dev.sebesta.dastlauncher.feature.home.applist

/**
 * Opens and closes the A–Z list. The list opens when the rail strip is touched or a jump goes to a section, and
 * closes on back, Home, a release on the favourites entry, or when the user scrolls it back to the start. A pure
 * function, so every rule is tested without a screen.
 */
internal object AppListMachine {
    fun reduce(state: AppListState, input: AppListInput): AppListState = when (input) {
        AppListInput.RailTouched -> state.opened()
        is AppListInput.RailReleased -> if (input.atTop) AppListState.Closed else state.copy(hasLeftTop = true)
        is AppListInput.JumpedTo -> if (input.entry > 0) state.opened().copy(hasLeftTop = true) else AppListState.Closed
        AppListInput.ReturnedToRest -> AppListState.Closed
        is AppListInput.ColumnAtTopChanged -> atTopChanged(state, input.atTop)
    }

    private fun AppListState.opened() = if (open) this else AppListState(open = true)

    private fun atTopChanged(state: AppListState, atTop: Boolean): AppListState = when {
        !state.open -> state
        !atTop -> state.copy(hasLeftTop = true)
        state.hasLeftTop -> AppListState.Closed
        else -> state
    }
}
