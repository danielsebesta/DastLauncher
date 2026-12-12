package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.floor

/** The rail's scrub gesture as a pure function (home and rail spec rules 25 to 35). */
internal object RailStateMachine {
    fun reduce(state: RailState, input: RailInput, config: RailConfig): RailTransition = when (input) {
        is RailInput.Down -> down(state, input, config)
        is RailInput.Move -> move(state, input, config)
        RailInput.Up -> up(state)
        RailInput.Cancel -> cancel(state)
    }

    private fun down(state: RailState, input: RailInput.Down, config: RailConfig): RailTransition {
        if (state != RailState.Idle || config.geometry.count == 0) return RailTransition(state)
        val selected = nearestSlot(config.geometry.position(input.y), config)
        return RailTransition(RailState.Scrubbing(selected, choosing = false), selectionEffects(selected, config))
    }

    private fun move(state: RailState, input: RailInput.Move, config: RailConfig): RailTransition {
        if (state !is RailState.Scrubbing) return RailTransition(state)
        val choosing = nextChoosing(state.choosing, input.inward, config)
        val effects = mutableListOf<RailEffect>()
        if (choosing != state.choosing) effects += RailEffect.ChoosingChanged(choosing)
        val selected = if (choosing) state.selected else nextSelection(state.selected, input.y, config)
        if (selected != state.selected) effects += selectionEffects(selected, config)
        return RailTransition(RailState.Scrubbing(selected, choosing), effects)
    }

    private fun up(state: RailState): RailTransition {
        if (state !is RailState.Scrubbing) return RailTransition(state)
        return RailTransition(RailState.Idle, listOf(RailEffect.Released(state.selected, state.choosing)))
    }

    private fun cancel(state: RailState): RailTransition {
        if (state !is RailState.Scrubbing) return RailTransition(state)
        return RailTransition(RailState.Idle, listOf(RailEffect.Cancelled))
    }

    /** The selection stays until the finger is clearly inside another slot, which stops flicker at boundaries. */
    private fun nextSelection(selected: Int, y: Float, config: RailConfig): Int {
        val position = config.geometry.position(y)
        val staysInside = position >= selected - config.hysteresis && position < selected + 1 + config.hysteresis
        return if (staysInside) selected else nearestSlot(position, config)
    }

    private fun nearestSlot(position: Float, config: RailConfig): Int =
        floor(position).toInt().coerceIn(0, config.geometry.count - 1)

    private fun nextChoosing(choosing: Boolean, inward: Float, config: RailConfig): Boolean = when {
        !config.chooseEnabled -> false
        choosing -> inward >= config.chooseDisengageDistance
        else -> inward >= config.chooseEngageDistance
    }

    private fun selectionEffects(selected: Int, config: RailConfig): List<RailEffect> = buildList {
        add(RailEffect.Selected(selected))
        if (config.ticksEnabled) add(RailEffect.Tick(config.tickStrengths[selected]))
    }
}
