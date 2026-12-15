package com.projects.pelayo.speedcubetimer.core.solve

sealed class TimeResult {
    data class Time(val ms: Long) : TimeResult()

    data object Dnf : TimeResult() {
        override fun toString() = "DNF"
    }

    val msOrNull: Long? get() = (this as? Time)?.ms
}
