package com.projects.pelayo.speedcubetimer.core.stats

import com.projects.pelayo.speedcubetimer.core.solve.SolveTimes
import com.projects.pelayo.speedcubetimer.core.solve.TimeResult
import kotlin.math.roundToLong

object WcaAverages {
    /** Times dropped on each side of an average of n - 5% rounded up  */
    fun trimCount(n: Int): Int = (n * 5 + 99) / 100

    /** Trimmed average of all times null if less than 3 times */
    fun trimmedAverage(times: SolveTimes): TimeResult? = trimmedAverage(times.values)

    private fun trimmedAverage(values: List<Long?>): TimeResult? {
        if (values.size < 3) return null

        val trim = trimCount(values.size)
        val dnfs = values.count { it == null }

        if (dnfs > trim)
            return TimeResult.Dnf

        // DNFs should take the last positions and fall in the upper trim
        val sorted = values.filterNotNull().toLongArray().apply { sort() }

        return TimeResult.Time(meanMs(sorted, trim, values.size - trim))
    }

    private fun meanMs(values: LongArray, from: Int = 0, to: Int = values.size): Long {
        var total = 0.0;

        for (i in from until to)
            total += values[i] / 1000.0

        return (total / (to - from) * 1000.0).roundToLong()
    }
}
