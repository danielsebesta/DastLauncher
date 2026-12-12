package dev.sebesta.dastlauncher.feature.home.list

object ListLayerMachine {
    fun reduce(state: ListLayerState, event: ListLayerEvent): ListLayerState = when (event) {
        is ListLayerEvent.Selected -> select(state, event.section)
        ListLayerEvent.Released -> release(state)
        ListLayerEvent.Cancelled -> if (state is ListLayerState.Scrubbing) state.before else state
        ListLayerEvent.Closed -> ListLayerState.Home
        ListLayerEvent.OpenedAtFirstSection -> ListLayerState.Parked(section = 0)
    }

    private fun select(state: ListLayerState, section: Int?): ListLayerState = when (state) {
        is ListLayerState.Scrubbing -> state.copy(section = section)
        else -> ListLayerState.Scrubbing(section, before = state)
    }

    private fun release(state: ListLayerState): ListLayerState {
        if (state !is ListLayerState.Scrubbing) return state
        return if (state.section == null) ListLayerState.Home else ListLayerState.Parked(state.section)
    }
}
