package dev.sebesta.dastlauncher.feature.home.column

/**
 * Decides how the rail moves the column (home and rail spec rules 25, 32, 33, 35 and 49). It is a pure function, so
 * the rules are tested without a screen; the screen carries out the effects.
 */
internal object ColumnPositionMachine {
    fun reduce(position: ColumnPosition, input: ColumnInput): ColumnTransition = when (input) {
        is ColumnInput.Selected -> select(position, input.entry)

        ColumnInput.Released -> ColumnTransition(ColumnPosition.Free)

        ColumnInput.Cancelled -> ColumnTransition(
            ColumnPosition.Free,
            if (position is ColumnPosition.Scrubbing) listOf(ColumnEffect.RestorePosition) else emptyList(),
        )

        ColumnInput.ReturnedToRest -> ColumnTransition(ColumnPosition.Free, listOf(ColumnEffect.ReturnToRest))

        is ColumnInput.OpenedAt -> ColumnTransition(ColumnPosition.Free, listOf(ColumnEffect.ShowEntry(input.entry)))
    }

    private fun select(position: ColumnPosition, entry: Int): ColumnTransition = when (position) {
        ColumnPosition.Free -> ColumnTransition(
            ColumnPosition.Scrubbing(entry),
            listOf(ColumnEffect.RememberPosition, ColumnEffect.ShowEntry(entry)),
        )

        is ColumnPosition.Scrubbing -> ColumnTransition(
            ColumnPosition.Scrubbing(entry),
            if (entry == position.entry) emptyList() else listOf(ColumnEffect.ShowEntry(entry)),
        )
    }
}
