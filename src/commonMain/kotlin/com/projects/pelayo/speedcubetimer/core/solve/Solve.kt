package com.projects.pelayo.speedcubetimer.core.solve

data class Solve(val rawMs: Long, val penalty: Penalty) {
    val effectiveMs: Long?
        get() = when (penalty) {
            Penalty.NONE -> rawMs
            Penalty.PLUS_TWO -> rawMs + PLUS_TWO_MS
            Penalty.DNF -> null
        }

    companion object {
        const val PLUS_TWO_MS = 2000L
    }
}
