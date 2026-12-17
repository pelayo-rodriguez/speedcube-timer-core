package com.projects.pelayo.speedcubetimer.core.inspection

import com.projects.pelayo.speedcubetimer.core.solve.Penalty

class InspectionRules private constructor(val seconds: Int) {
    data class Warning(val elapsedMs: Long, val warning: InspectionWarning)

    val durationMs: Long = seconds * 1000L

    val warnings: List<Warning> = WARNING_MS_LEFT
        .map { [msLeft, warning] -> Warning(durationMs - msLeft, warning) }
        .filter { it.elapsedMs > 0 }

    fun warningsDue(elapsedMs: Long): Int = warnings.count { elapsedMs >= it.elapsedMs }

    fun penalty(elapsedMs: Long): Penalty {
        if (elapsedMs >= durationMs + PLUS_TWO_GRACE_MS)
            return Penalty.DNF

        if (elapsedMs > durationMs)
            return Penalty.PLUS_TWO

        return Penalty.NONE
    }

    companion object {
        const val WCA_SECONDS = 15
        const val PLUS_TWO_GRACE_MS = 2000L
        val PRESET_SECONDS = listOf(8, 15, 20, 30)
        val CUSTOM_SECONDS = 5..60
        private val WARNING_MS_LEFT = listOf(
            7000L to InspectionWarning.SEVEN_SECONDS_LEFT,
            3000L to InspectionWarning.THREE_SECONDS_LEFT
        )

        fun of(seconds: Int): InspectionRules? {
            if (seconds <= 0)
                return null

            return InspectionRules(minOf(seconds, CUSTOM_SECONDS.last))
        }
    }
}
