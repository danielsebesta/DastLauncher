package dev.sebesta.dastlauncher.feature.home.rail

internal class RailUnfold {
    private var anchorY = 0f
    private var layout: RailLayout? = null
    private var open = RailGeometry(top = 0f, pitch = 0f, count = 0)

    fun start(anchorY: Float) {
        this.anchorY = anchorY
        layout = null
    }

    fun geometry(current: RailLayout): RailGeometry {
        if (layout !== current) {
            layout = current
            open = current.room?.let { around(anchorY, current.geometry, it) } ?: current.geometry
        }
        return open
    }

    companion object {
        fun around(anchorY: Float, rest: RailGeometry, room: RailRoom): RailGeometry {
            if (rest.count == 0 || rest.pitch <= 0f) return rest
            val anchor = rest.onRail(anchorY)
            val growth = minOf(
                room.pitch / rest.pitch,
                share(room = anchor - room.top, used = anchor - rest.top),
                share(room = room.bottom - anchor, used = rest.bottom - anchor),
            ).coerceAtLeast(1f)
            return RailGeometry(
                top = anchor - (anchor - rest.top) * growth,
                pitch = rest.pitch * growth,
                count = rest.count,
            )
        }

        private fun share(room: Float, used: Float): Float =
            if (used > 0f) room / used else Float.POSITIVE_INFINITY
    }
}
