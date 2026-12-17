package com.projects.pelayo.speedcubetimer.core.inspection

import com.projects.pelayo.speedcubetimer.core.casesJson
import com.projects.pelayo.speedcubetimer.core.penalty
import com.projects.pelayo.speedcubetimer.core.readCases
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlinx.serialization.Serializable

@Serializable
private class InspectionCases(
    val durations: List<DurationCase>,
    val penalties: List<PenaltyCase>,
    val warningsDue: List<WarningsDueCase>,
)

@Serializable
private class DurationCase(val name: String, val seconds: Int, val expectedSeconds: Int?, val expectedWarnings: List<WarningCase>)

@Serializable
private class WarningCase(val elapsedMs: Long, val warning: String)

@Serializable
private class PenaltyCase(val seconds: Int, val elapsedMs: Long, val expected: String)

@Serializable
private class WarningsDueCase(val seconds: Int, val elapsedMs: Long, val expected: Int)

/** Inspection rules: the cases in `cases/inspection.json`. */
class InspectionRulesTest {

    private val cases = casesJson.decodeFromString<InspectionCases>(readCases("inspection.json"))

    @Test
    fun durations() {
        assertTrue(cases.durations.isNotEmpty())
        for (case in cases.durations) {
            val rules = InspectionRules.of(case.seconds)
            assertEquals(case.expectedSeconds, rules?.seconds, case.name)
            val warnings = rules?.warnings.orEmpty().map { it.elapsedMs to warning(it.warning) }
            assertEquals(case.expectedWarnings.map { it.elapsedMs to it.warning }, warnings, case.name)
        }
    }

    @Test
    fun penalties() {
        assertTrue(cases.penalties.isNotEmpty())
        for (case in cases.penalties) {
            val rules = InspectionRules.of(case.seconds) ?: fail("${case.seconds} s has no inspection")
            assertEquals(penalty(case.expected), rules.penalty(case.elapsedMs), "${case.seconds} s, ${case.elapsedMs} ms")
        }
    }

    @Test
    fun warningsDue() {
        assertTrue(cases.warningsDue.isNotEmpty())
        for (case in cases.warningsDue) {
            val rules = InspectionRules.of(case.seconds) ?: fail("${case.seconds} s has no inspection")
            assertEquals(case.expected, rules.warningsDue(case.elapsedMs), "${case.seconds} s, ${case.elapsedMs} ms")
        }
    }

    private fun warning(warning: InspectionWarning) = when (warning) {
        InspectionWarning.SEVEN_SECONDS_LEFT -> "sevenSecondsLeft"
        InspectionWarning.THREE_SECONDS_LEFT -> "threeSecondsLeft"
    }

}
