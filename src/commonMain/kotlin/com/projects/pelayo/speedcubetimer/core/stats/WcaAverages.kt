package com.projects.pelayo.speedcubetimer.core.stats

import com.projects.pelayo.speedcubetimer.core.solve.SolveTimes
import com.projects.pelayo.speedcubetimer.core.solve.TimeResult
import kotlin.math.roundToLong

object WcaAverages {
    /** Times dropped on each side of an average of n - 5% rounded up  */
    fun trimCount(n: Int): Int = (n * 5 + 99) / 100

    /** Trimmed average of all times null if less than 3 times */
    fun trimmedAverage(times: SolveTimes): TimeResult? = trimmedAverage(times.values)

    /** Untrimmed mean, if any of the times is DNF, then the result is DNF */
    fun mean(times: SolveTimes): TimeResult? {
        if (times.values.isEmpty())
            return null

        if (times.values.contains(null))
            return TimeResult.Dnf

        // Add from the most recent, to the oldest one
        val sum = meanMs(times.values.asReversed().map { it!! }.toLongArray())

        return TimeResult.Time(sum)
    }

    /** Mean of the valid times (without DNFs) If we get any DNF we treat it as a null with no time */
    fun meanOfValid(times: SolveTimes): TimeResult? {
        if (times.values.isEmpty())
            return null

        if (times.values.all { it == null })
            return TimeResult.Dnf

        return mean(SolveTimes.ofEffectiveMs(times.values.filter { time -> time != null }))
    }

    /** AoN of the last n times, if n < 3 then null, if there are less than n times also null */
    fun averageOfLast(n: Int, times: SolveTimes): TimeResult? {
        if (n < 3 || times.values.size < n)
            return null

        return trimmedAverage(times.values.subList(times.values.size - n, times.values.size))
    }

    /** MoN of the last n times, null if there are fewer than n times or n < 1 */
    fun meanOfLast(n: Int, times: SolveTimes): TimeResult? {
        if (n < 1 || times.values.size < n)
            return null

        return mean(SolveTimes.ofEffectiveMs(times.values.subList(times.values.size - n, times.values.size)))
    }

    /** Best valid time. If all the times are DNF then DNF it is */
    fun best(times: SolveTimes): TimeResult? {
        if (times.values.isEmpty())
            return null

        if (times.values.all { it == null })
            return TimeResult.Dnf

        return TimeResult.Time(times.values.filterNotNull().min())
    }

    /** Best Average of N over every window of N consecutive times */
    fun bestAverage(n: Int, times: SolveTimes): TimeResult? {
        if (n < 3 || times.values.size < n)
            return null

        val averageOfWindow = times.values.windowed(n) {
            window -> trimmedAverage(window)
        }

        return best(SolveTimes.ofEffectiveMs(averageOfWindow.map { it?.msOrNull }))
    }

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
        var total = 0.0

        for (i in from until to)
            total += values[i] / 1000.0

        return (total / (to - from) * 1000.0).roundToLong()
    }
}
