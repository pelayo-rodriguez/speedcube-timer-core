package com.projects.pelayo.speedcubetimer.core

import com.projects.pelayo.speedcubetimer.core.solve.Penalty
import kotlin.test.fail
import kotlinx.serialization.json.Json

expect fun readCases(name: String): String

val casesJson = Json { ignoreUnknownKeys = true }

fun penalty(value: String): Penalty = when (value) {
    "none" -> Penalty.NONE
    "plusTwo" -> Penalty.PLUS_TWO
    "dnf" -> Penalty.DNF
    else -> fail("Unknown penalty: $value")
}
