package com.projects.pelayo.speedcubetimer.core.solve

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SolveTest {

    @Test
    fun effectiveMsWithoutPenalty() {
        assertEquals(12345L, Solve(12345, Penalty.NONE).effectiveMs)
    }

    @Test
    fun plusTwoAddsTwoSeconds() {
        assertEquals(14345L, Solve(12345, Penalty.PLUS_TWO).effectiveMs)
        assertEquals(2450L, Solve(450, Penalty.PLUS_TWO).effectiveMs)
    }

    @Test
    fun dnfHasNoEffectiveTime() {
        assertNull(Solve(12345, Penalty.DNF).effectiveMs)
    }

    @Test
    fun solveTimesFromSolvesUseEffectiveTimes() {
        val solves = listOf(Solve(10000, Penalty.NONE), Solve(12000, Penalty.PLUS_TWO), Solve(9000, Penalty.DNF))
        assertEquals(SolveTimes.ofEffectiveMs(listOf(10000L, 14000L, null)), SolveTimes.of(solves))
    }

    @Test
    fun timeResultMs() {
        assertEquals(12345L, TimeResult.Time(12345).msOrNull)
        assertNull(TimeResult.Dnf.msOrNull)
    }
}
