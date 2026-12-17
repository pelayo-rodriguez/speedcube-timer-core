package com.projects.pelayo.speedcubetimer.core

import java.io.File

actual fun readCases(name: String): String = File(System.getProperty("cases.dir"), name).readText()
