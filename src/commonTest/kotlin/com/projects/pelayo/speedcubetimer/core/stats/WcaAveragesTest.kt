package com.projects.pelayo.speedcubetimer.core.stats

import com.projects.pelayo.speedcubetimer.core.solve.SolveTimes
import com.projects.pelayo.speedcubetimer.core.solve.TimeResult
import kotlin.math.ceil
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WcaAveragesTest {
    @Test
    fun trimCountIsFivePercentRoundedUp() {
        for (n in 1..20000)
            assertEquals(ceil(n * 0.05).toInt(), WcaAverages.trimCount(n), "n=$n")
    }

    @Test
    fun ao5() {
        assertEquals(TimeResult.Time(11000), average(10000, 12000, 11000, 15000, 9000))
    }

    @Test
    fun ao5WithOneDnfCountsItAsTheWorst() {
        assertEquals(TimeResult.Time(12333), average(10000, 12000, null, 15000, 9000))
    }

    @Test
    fun ao5WithTwoDnfsIsDnf() {
        assertEquals(TimeResult.Dnf, average(10000, 12000, null, null, 9000))
    }

    @Test
    fun ao12() {
        assertEquals(TimeResult.Time(13275), average(12340, 15120, 11800, 9870, 14500, 13010, 12990, 16200, 10450, 13800, 12540, 18300))
    }

    @Test
    fun ao50DropsThreeOnEachSide() {
        val times = List<Long?>(50) { 10000L + it * 100 }
        assertEquals(TimeResult.Time(12450), WcaAverages.trimmedAverage(SolveTimes.ofEffectiveMs(times)))
    }

    @Test
    fun ao100WithSixDnfsIsDnf() {
        val times = List(100) {
            if (it < 6)
                null
            else
                10000L + it
        }

        assertEquals(TimeResult.Dnf, WcaAverages.trimmedAverage(SolveTimes.ofEffectiveMs(times)))
    }

    @Test
    fun fewerThanThreeHasNoAverage() {
        assertNull(average(10000, 12000))
    }

    @Test
    fun roundsToNearestMs() {
        assertEquals(TimeResult.Time(1001), average(1000, 1000, 1001, 1003, 1003))
        assertEquals(TimeResult.Time(1002), average(1000, 1001, 1002, 1002, 1005))
    }

    @Test
    fun mo3IsTheUntrimmedMean() {
        assertEquals(TimeResult.Time(14000), WcaAverages.mean(times(10000, 20000, 12000)))
    }

    @Test
    fun meanWithOneDnfIsDnf() {
        assertEquals(TimeResult.Dnf, WcaAverages.mean(times(10000, null, 12000)))
    }

    @Test
    fun meanIsSummedFromNewestToOldest() {
        assertEquals(TimeResult.Time(10902), WcaAverages.mean(times(8206, 8727, 11022, 15651)))
    }

    @Test
    fun meanOfValidLeavesDnfsOut() {
        assertEquals(TimeResult.Time(11000), WcaAverages.meanOfValid(times(10000, null, 12000)))
        assertEquals(TimeResult.Time(10460), WcaAverages.meanOfValid(times(12322, 10465, 8279, 10772)))
    }

    @Test
    fun best() {
        assertEquals(TimeResult.Time(9000), WcaAverages.best(times(12000, null, 9000, 11000)))
    }

    @Test
    fun allDnfIsDnfAndNoTimesIsNull() {
        val dnfs = times(null, null, null)
        assertEquals(TimeResult.Dnf, WcaAverages.mean(dnfs))
        assertEquals(TimeResult.Dnf, WcaAverages.meanOfValid(dnfs))
        assertEquals(TimeResult.Dnf, WcaAverages.best(dnfs))
        assertNull(WcaAverages.mean(times()))
        assertNull(WcaAverages.meanOfValid(times()))
        assertNull(WcaAverages.best(times()))
    }

    @Test
    fun averageOfLastUsesTheMostRecentTimes() {
        assertEquals(TimeResult.Time(11000), WcaAverages.averageOfLast(5, times(30000, 10000, 12000, 11000, 15000, 9000)))
        assertNull(WcaAverages.averageOfLast(5, times(10000, 12000, 11000, 15000)))
        assertNull(WcaAverages.averageOfLast(2, times(10000, 12000, 11000)))
    }

    @Test
    fun meanOfLastUsesTheMostRecentTimes() {
        assertEquals(TimeResult.Time(11000), WcaAverages.meanOfLast(3, times(null, 10000, 12000, 11000)))
        assertNull(WcaAverages.meanOfLast(3, times(10000, 12000)))
        assertNull(WcaAverages.meanOfLast(0, times(10000)))
    }
    @Test
    fun bestAverageIsTheLowestWindow() {
        val times = times(30000, 9000, 8000, 7000, 6000, 5000, 20000, 20000, 20000, 20000, 20000)
        assertEquals(TimeResult.Time(7000), WcaAverages.bestAverage(5, times))
    }

    @Test
    fun bestAverageWithRepeatedTimes() {
        val times = times(10000, 10000, 10000, 12000, 10000, 9000, 10000, 10000, 9000)
        assertEquals(TimeResult.Time(9667), WcaAverages.bestAverage(5, times))
    }

    @Test
    fun bestAverageSkipsDnfWindows() {
        assertEquals(TimeResult.Time(12000), WcaAverages.bestAverage(5, times(14000, 13000, 12000, 11000, 10000, null, null)))
        assertEquals(TimeResult.Dnf, WcaAverages.bestAverage(5, times(null, null, null, null, null, null)))
    }

    @Test
    fun bestAverageNeedsAtLeastOneWindow() {
        assertNull(WcaAverages.bestAverage(5, times(1000, 2000, 3000, 4000)))
        assertNull(WcaAverages.bestAverage(2, times(1000, 2000, 3000)))
    }

    @Test
    fun bestAverageMatchesEachWindow() {
        val random = Random(5)
        repeat(500) {
            val values = List(random.nextInt(0, 60)) { if (random.nextInt(10) == 0) null else random.nextLong(8000, 14000) }
            for (n in listOf(3, 5, 12, 25)) {
                val windows = (n..values.size).mapNotNull { WcaAverages.trimmedAverage(SolveTimes.ofEffectiveMs(values.subList(it - n, it))) }
                val best = windows.filterIsInstance<TimeResult.Time>().minByOrNull { it.ms } ?: windows.firstOrNull()
                assertEquals(best, WcaAverages.bestAverage(n, SolveTimes.ofEffectiveMs(values)), "n=$n $values")
            }
        }
    }

    private fun average(vararg times: Long?) = WcaAverages.trimmedAverage(SolveTimes.ofEffectiveMs(times.toList()))
    private fun times(vararg times: Long?) = SolveTimes.ofEffectiveMs(times.toList())
}
