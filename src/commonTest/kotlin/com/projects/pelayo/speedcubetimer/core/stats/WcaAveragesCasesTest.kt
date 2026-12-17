package com.projects.pelayo.speedcubetimer.core.stats

import com.projects.pelayo.speedcubetimer.core.casesJson
import com.projects.pelayo.speedcubetimer.core.readCases
import com.projects.pelayo.speedcubetimer.core.solve.SolveTimes
import com.projects.pelayo.speedcubetimer.core.solve.TimeResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlinx.serialization.Serializable

@Serializable
private class AverageCases(val trimCounts: List<TrimCountCase>, val averages: List<AverageCase>)

@Serializable
private class TrimCountCase(val n: Int, val trim: Int)

@Serializable
private class AverageCase(val name: String, val function: String, val n: Int?, val times: List<Long?>, val expected: Expected)

@Serializable
private class Expected(val result: String, val ms: Long?)

class WcaAveragesCasesTest {

    private val cases = casesJson.decodeFromString<AverageCases>(readCases("averages.json"))

    @Test
    fun trimCounts() {
        assertTrue(cases.trimCounts.isNotEmpty())

        for (case in cases.trimCounts)
            assertEquals(case.trim, WcaAverages.trimCount(case.n), "n=${case.n}")
    }

    @Test
    fun averages() {
        assertTrue(cases.averages.isNotEmpty())

        for (case in cases.averages)
            assertEquals(expected(case), actual(case), case.name)
    }

    private fun actual(case: AverageCase): TimeResult? {
        val times = SolveTimes.ofEffectiveMs(case.times)
        return when (case.function) {
            "trimmedAverage" -> WcaAverages.trimmedAverage(times)
            "mean" -> WcaAverages.mean(times)
            "meanOfValid" -> WcaAverages.meanOfValid(times)
            "best" -> WcaAverages.best(times)
            "averageOfLast" -> WcaAverages.averageOfLast(case.n!!, times)
            "meanOfLast" -> WcaAverages.meanOfLast(case.n!!, times)
            "bestAverage" -> WcaAverages.bestAverage(case.n!!, times)
            else -> fail("Unknown function ${case.function}")
        }
    }

    private fun expected(case: AverageCase): TimeResult? = when (case.expected.result) {
        "time" -> TimeResult.Time(case.expected.ms!!)
        "dnf" -> TimeResult.Dnf
        "none" -> null
        else -> fail("Unknown result ${case.expected.result}")
    }
}
