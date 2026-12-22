package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.floor

internal object RailStateMachine {
    fun reduce(
        state: RailState,
        input: RailInput,
        config: RailConfig,
        geometry: RailGeometry = config.geometry,
    ): RailTransition = when (input) {
        is RailInput.Down -> down(state, input, config, geometry)
        is RailInput.Move -> move(state, input, config, geometry)
        RailInput.Up -> up(state)
        RailInput.Cancel -> cancel(state)
    }

    private fun down(
        state: RailState,
        input: RailInput.Down,
        config: RailConfig,
        geometry: RailGeometry,
    ): RailTransition {
        if (state != RailState.Idle || geometry.count == 0) return RailTransition(state)
        val selected = nearestSlot(geometry.position(input.y), geometry)
        return RailTransition(RailState.Scrubbing(selected, choosing = false), selectionEffects(selected, config))
    }

    private fun move(
        state: RailState,
        input: RailInput.Move,
        config: RailConfig,
        geometry: RailGeometry,
    ): RailTransition {
        if (state !is RailState.Scrubbing) return RailTransition(state)
        val choosing = nextChoosing(state.choosing, input.inward, config)
        val effects = mutableListOf<RailEffect>()
        if (choosing != state.choosing) effects += RailEffect.ChoosingChanged(choosing)
        val selected = if (choosing) state.selected else nextSelection(state.selected, input.y, config, geometry)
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

    private fun nextSelection(selected: Int, y: Float, config: RailConfig, geometry: RailGeometry): Int {
        val position = geometry.position(y)
        val staysInside = position >= selected - config.hysteresis && position < selected + 1 + config.hysteresis
        return if (staysInside) selected else nearestSlot(position, geometry)
    }

    private fun nearestSlot(position: Float, geometry: RailGeometry): Int =
        floor(position).toInt().coerceIn(0, geometry.count - 1)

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
