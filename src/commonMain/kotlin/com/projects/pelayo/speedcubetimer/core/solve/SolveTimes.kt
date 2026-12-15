package com.projects.pelayo.speedcubetimer.core.solve

class SolveTimes private constructor(internal val values: List<Long?>) {
    override fun equals(other: Any?) = other is SolveTimes && values == other.values

    override fun hashCode() = values.hashCode()

    override fun toString(): String = values.toString()

    companion object {
        fun of(solves: List<Solve>): SolveTimes = SolveTimes(solves.map { it.effectiveMs })

        fun ofEffectiveMs(times: List<Long?>): SolveTimes = SolveTimes(times.toList())
    }
}
