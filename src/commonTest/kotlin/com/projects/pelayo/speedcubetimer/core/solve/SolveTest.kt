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
}
