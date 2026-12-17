package com.projects.pelayo.speedcubetimer.core.solve

import com.projects.pelayo.speedcubetimer.core.casesJson
import com.projects.pelayo.speedcubetimer.core.penalty
import com.projects.pelayo.speedcubetimer.core.readCases
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.Serializable

@Serializable
private class SolveCases(val solves: List<SolveCase>)

@Serializable
private class SolveCase(val name: String, val rawMs: Long, val penalty: String, val expectedEffectiveMs: Long?)

class SolveCasesTest {

    @Test
    fun effectiveMs() {
        val cases = casesJson.decodeFromString<SolveCases>(readCases("solves.json")).solves
        assertTrue(cases.isNotEmpty())

        for (case in cases)
            assertEquals(case.expectedEffectiveMs, Solve(case.rawMs, penalty(case.penalty)).effectiveMs, case.name)
    }
}
